package com.hjc.kgms.service.impl;

import com.hjc.kgms.common.PageResponse;
import com.hjc.kgms.enums.ResourceVisibility;
import com.hjc.kgms.exception.BusinessException;
import com.hjc.kgms.mapper.ClassMapper;
import com.hjc.kgms.mapper.FavoriteMapper;
import com.hjc.kgms.mapper.ResourceMapper;
import com.hjc.kgms.mapper.TagMapper;
import com.hjc.kgms.mapper.ThemeMapper;
import com.hjc.kgms.model.dto.ResourceUpdateDTO;
import com.hjc.kgms.model.dto.ResourceUploadDTO;
import com.hjc.kgms.model.dto.SearchFilterDTO;
import com.hjc.kgms.model.entity.KgClass;
import com.hjc.kgms.model.entity.KgResource;
import com.hjc.kgms.model.entity.KgTheme;
import com.hjc.kgms.model.vo.HotTagVO;
import com.hjc.kgms.model.vo.ResourceVO;
import com.hjc.kgms.model.vo.UploadBatchResultVO;
import com.hjc.kgms.model.vo.UploadFailedItemVO;
import com.hjc.kgms.security.AuthUserDetails;
import com.hjc.kgms.service.MetadataExtractService;
import com.hjc.kgms.service.ResourceService;
import com.hjc.kgms.storage.StorageManager;
import com.hjc.kgms.storage.StorageResult;
import com.hjc.kgms.util.FilenameMetaParser;
import com.hjc.kgms.util.FilenameParseResult;
import com.hjc.kgms.util.MetadataExtractResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ResourceServiceImpl implements ResourceService {

    private static final DateTimeFormatter KEY_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final ResourceMapper resourceMapper;
    private final ClassMapper classMapper;
    private final ThemeMapper themeMapper;
    private final TagMapper tagMapper;
    private final FavoriteMapper favoriteMapper;
    private final MetadataExtractService metadataExtractService;
    private final StorageManager storageManager;
    private final FilenameMetaParser filenameMetaParser;

    public ResourceServiceImpl(ResourceMapper resourceMapper,
                               ClassMapper classMapper,
                               ThemeMapper themeMapper,
                               TagMapper tagMapper,
                               FavoriteMapper favoriteMapper,
                               MetadataExtractService metadataExtractService,
                               StorageManager storageManager,
                               FilenameMetaParser filenameMetaParser) {
        this.resourceMapper = resourceMapper;
        this.classMapper = classMapper;
        this.themeMapper = themeMapper;
        this.tagMapper = tagMapper;
        this.favoriteMapper = favoriteMapper;
        this.metadataExtractService = metadataExtractService;
        this.storageManager = storageManager;
        this.filenameMetaParser = filenameMetaParser;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadBatchResultVO upload(MultipartFile[] files, ResourceUploadDTO dto, AuthUserDetails currentUser) {
        if (files == null || files.length == 0) {
            throw new BusinessException("至少上传一个文件");
        }

        List<Long> manualClassIds = parseCsvIds(dto.getClassIds());
        List<Long> manualThemeIds = parseCsvIds(dto.getThemeIds());
        List<Long> tagIds = parseCsvIds(dto.getTagIds());
        LocalDate manualActivityDate = dto.getActivityDate();

        String visibility = normalizeVisibility(dto.getVisibility());
        Map<String, Long> classNameMap = buildClassNameMap();
        Map<String, Long> themeNameMap = buildThemeNameMap();

        List<ResourceVO> successList = new ArrayList<>();
        List<UploadFailedItemVO> failedList = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                failedList.add(buildFailedItem(file == null ? "" : file.getOriginalFilename(), "文件为空，跳过上传"));
                continue;
            }

            StorageResult storage = null;
            Long resourceId = null;
            try {
                ResolvedUploadFields fields = resolveUploadFields(
                        file,
                        manualClassIds,
                        manualThemeIds,
                        manualActivityDate,
                        classNameMap,
                        themeNameMap,
                        visibility,
                        currentUser
                );

                MetadataExtractResult extracted = metadataExtractService.extract(file);
                String objectKey = buildObjectKey(file.getOriginalFilename());
                try (InputStream is = file.getInputStream()) {
                    storage = storageManager.upload(objectKey, is, file.getSize(), file.getContentType());
                }

                KgResource resource = new KgResource();
                resource.setTitle(buildTitle(dto.getTitle(), file.getOriginalFilename(), files.length));
                resource.setOriginalFilename(file.getOriginalFilename());
                resource.setObjectKey(storage.getObjectKey());
                resource.setStorageProvider(storage.getProvider());
                resource.setFileUrl(storage.getUrl());
                resource.setFileSize(file.getSize());
                resource.setFileType(extracted.getResourceType().name());
                resource.setMimeType(extracted.getMimeType());
                resource.setDescription(dto.getDescription());
                resource.setUploaderId(currentUser.getId());
                resource.setVisibility(visibility);
                resource.setActivityDate(fields.getActivityDate());
                resource.setExtractedMetadata(extracted.getMetadataJson());
                resource.setSearchableText(extracted.getSearchableText());

                resourceMapper.insert(resource);
                resourceId = resource.getId();
                bindRelations(resource.getId(), fields.getClassIds(), fields.getThemeIds(), tagIds);
                successList.add(getById(resource.getId(), currentUser));
            } catch (BusinessException ex) {
                cleanupFailedResource(resourceId);
                safeDeleteObject(storage);
                failedList.add(buildFailedItem(file.getOriginalFilename(), ex.getMessage()));
            } catch (Exception ex) {
                cleanupFailedResource(resourceId);
                safeDeleteObject(storage);
                failedList.add(buildFailedItem(file.getOriginalFilename(), "上传失败: " + ex.getMessage()));
            }
        }

        UploadBatchResultVO result = new UploadBatchResultVO();
        result.setTotalCount(files.length);
        result.setSuccessCount(successList.size());
        result.setFailCount(failedList.size());
        result.setSuccessList(successList);
        result.setFailedList(failedList);
        return result;
    }

    @Override
    public ResourceVO getById(Long id, AuthUserDetails currentUser) {
        KgResource resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }
        assertCanAccess(resource, currentUser);
        ResourceVO vo = resourceMapper.selectVoById(id);
        enrichResource(vo, currentUser);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResourceVO update(Long id, ResourceUpdateDTO dto, AuthUserDetails currentUser) {
        KgResource existing = resourceMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "资源不存在");
        }
        assertCanManage(existing, currentUser);

        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setVisibility(normalizeVisibility(dto.getVisibility()));
        existing.setActivityDate(dto.getActivityDate());
        resourceMapper.update(existing);

        resourceMapper.deleteResourceClasses(id);
        resourceMapper.deleteResourceThemes(id);
        resourceMapper.deleteResourceTags(id);

        List<Long> classIds = normalizeClassIdsForVisibility(dto.getClassIds(), existing.getVisibility(), currentUser);
        bindRelations(id, classIds, dto.getThemeIds(), dto.getTagIds());

        return getById(id, currentUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, AuthUserDetails currentUser) {
        KgResource existing = resourceMapper.selectById(id);
        if (existing == null) {
            return;
        }
        assertCanManage(existing, currentUser);
        resourceMapper.deleteResourceClasses(id);
        resourceMapper.deleteResourceThemes(id);
        resourceMapper.deleteResourceTags(id);
        resourceMapper.deleteById(id);
        storageManager.delete(existing.getStorageProvider(), existing.getObjectKey());
    }

    @Override
    public PageResponse<ResourceVO> search(SearchFilterDTO filter, AuthUserDetails currentUser) {
        SearchFilterDTO normalized = normalizeSearch(filter);
        boolean isPrincipal = isPrincipal(currentUser);
        Long classId = currentUser.getClassId() == null ? -1L : currentUser.getClassId();

        int offset = (normalized.getPageNo() - 1) * normalized.getPageSize();
        List<ResourceVO> records = resourceMapper.search(normalized, offset, normalized.getPageSize(), isPrincipal, currentUser.getId(), classId);
        Long total = resourceMapper.countSearch(normalized, isPrincipal, currentUser.getId(), classId);

        records.forEach(item -> enrichResource(item, currentUser));
        return new PageResponse<>(total == null ? 0L : total, normalized.getPageNo(), normalized.getPageSize(), records);
    }

    @Override
    public List<ResourceVO> recent(Integer limit, AuthUserDetails currentUser) {
        int safeLimit = limit == null || limit <= 0 ? 10 : Math.min(limit, 50);
        boolean isPrincipal = isPrincipal(currentUser);
        Long classId = currentUser.getClassId() == null ? -1L : currentUser.getClassId();
        List<ResourceVO> records = resourceMapper.selectRecent(safeLimit, isPrincipal, currentUser.getId(), classId);
        records.forEach(item -> enrichResource(item, currentUser));
        return records;
    }

    @Override
    public List<HotTagVO> hotTags(Integer limit, AuthUserDetails currentUser) {
        int safeLimit = limit == null || limit <= 0 ? 10 : Math.min(limit, 50);
        boolean isPrincipal = isPrincipal(currentUser);
        Long classId = currentUser.getClassId() == null ? -1L : currentUser.getClassId();
        return tagMapper.selectHotTags(safeLimit, isPrincipal, currentUser.getId(), classId);
    }

    @Override
    public void favorite(Long resourceId, AuthUserDetails currentUser) {
        KgResource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }
        assertCanAccess(resource, currentUser);
        favoriteMapper.insert(currentUser.getId(), resourceId);
    }

    @Override
    public void unfavorite(Long resourceId, AuthUserDetails currentUser) {
        favoriteMapper.delete(currentUser.getId(), resourceId);
    }

    @Override
    public PageResponse<ResourceVO> myFavorites(Integer pageNo, Integer pageSize, AuthUserDetails currentUser) {
        int pno = pageNo == null || pageNo <= 0 ? 1 : pageNo;
        int psz = pageSize == null || pageSize <= 0 ? 10 : Math.min(pageSize, 50);
        int offset = (pno - 1) * psz;

        boolean isPrincipal = isPrincipal(currentUser);
        Long classId = currentUser.getClassId() == null ? -1L : currentUser.getClassId();
        List<ResourceVO> records = resourceMapper.selectFavorites(currentUser.getId(), offset, psz, isPrincipal, classId);
        Long total = resourceMapper.countFavorites(currentUser.getId(), isPrincipal, classId);

        records.forEach(item -> enrichResource(item, currentUser));
        return new PageResponse<>(total == null ? 0L : total, pno, psz, records);
    }

    @Override
    public InputStream downloadStream(Long resourceId, AuthUserDetails currentUser) {
        KgResource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }
        assertCanAccess(resource, currentUser);
        return storageManager.download(resource.getStorageProvider(), resource.getObjectKey());
    }

    private ResolvedUploadFields resolveUploadFields(MultipartFile file,
                                                     List<Long> manualClassIds,
                                                     List<Long> manualThemeIds,
                                                     LocalDate manualActivityDate,
                                                     Map<String, Long> classNameMap,
                                                     Map<String, Long> themeNameMap,
                                                     String visibility,
                                                     AuthUserDetails currentUser) {
        FilenameParseResult parseResult = filenameMetaParser.parse(file.getOriginalFilename());

        List<Long> effectiveClassIds = manualClassIds == null ? new ArrayList<>() : new ArrayList<>(manualClassIds);
        List<Long> effectiveThemeIds = manualThemeIds == null ? new ArrayList<>() : new ArrayList<>(manualThemeIds);
        LocalDate effectiveActivityDate = manualActivityDate;

        // Manual-first: only attempt filename fill when a field is missing.
        if (effectiveClassIds.isEmpty() && parseResult.isStructureValid()) {
            Long classId = classNameMap.get(parseResult.getClassName());
            if (classId != null) {
                effectiveClassIds = Collections.singletonList(classId);
            }
        }

        if (effectiveThemeIds.isEmpty() && parseResult.isStructureValid()) {
            Long themeId = themeNameMap.get(parseResult.getThemeName());
            if (themeId != null) {
                effectiveThemeIds = Collections.singletonList(themeId);
            }
        }

        if (effectiveActivityDate == null && parseResult.isStructureValid() && parseResult.getActivityDate() != null) {
            effectiveActivityDate = parseResult.getActivityDate();
        }

        effectiveClassIds = normalizeClassIdsForVisibility(effectiveClassIds, visibility, currentUser);
        return new ResolvedUploadFields(effectiveClassIds, effectiveThemeIds, effectiveActivityDate);
    }

    private Map<String, Long> buildClassNameMap() {
        List<KgClass> classes = classMapper.selectAll();
        Map<String, Long> result = new LinkedHashMap<>();
        if (classes == null) {
            return result;
        }
        for (KgClass item : classes) {
            if (item == null || StringUtils.isBlank(item.getClassName()) || item.getId() == null) {
                continue;
            }
            result.put(item.getClassName().trim(), item.getId());
        }
        return result;
    }

    private Map<String, Long> buildThemeNameMap() {
        List<KgTheme> themes = themeMapper.selectAll();
        Map<String, Long> result = new LinkedHashMap<>();
        if (themes == null) {
            return result;
        }
        for (KgTheme item : themes) {
            if (item == null || StringUtils.isBlank(item.getThemeName()) || item.getId() == null) {
                continue;
            }
            result.put(item.getThemeName().trim(), item.getId());
        }
        return result;
    }

    private UploadFailedItemVO buildFailedItem(String originalFilename, String reason) {
        UploadFailedItemVO item = new UploadFailedItemVO();
        item.setOriginalFilename(StringUtils.defaultIfBlank(originalFilename, "unknown"));
        item.setReason(reason);
        return item;
    }

    private void safeDeleteObject(StorageResult storage) {
        if (storage == null || StringUtils.isBlank(storage.getObjectKey()) || StringUtils.isBlank(storage.getProvider())) {
            return;
        }
        try {
            storageManager.delete(storage.getProvider(), storage.getObjectKey());
        } catch (Exception ignored) {
        }
    }

    private void cleanupFailedResource(Long resourceId) {
        if (resourceId == null) {
            return;
        }
        try {
            resourceMapper.deleteResourceClasses(resourceId);
            resourceMapper.deleteResourceThemes(resourceId);
            resourceMapper.deleteResourceTags(resourceId);
            resourceMapper.deleteById(resourceId);
        } catch (Exception ignored) {
        }
    }

    private void bindRelations(Long resourceId, List<Long> classIds, List<Long> themeIds, List<Long> tagIds) {
        if (classIds != null) {
            for (Long id : classIds) {
                resourceMapper.insertResourceClass(resourceId, id);
            }
        }
        if (themeIds != null) {
            for (Long id : themeIds) {
                resourceMapper.insertResourceTheme(resourceId, id);
            }
        }
        if (tagIds != null) {
            for (Long id : tagIds) {
                resourceMapper.insertResourceTag(resourceId, id);
            }
        }
    }

    private void enrichResource(ResourceVO vo, AuthUserDetails user) {
        vo.setClasses(classMapper.selectOptionsByResourceId(vo.getId()));
        vo.setThemes(themeMapper.selectOptionsByResourceId(vo.getId()));
        vo.setTags(tagMapper.selectOptionsByResourceId(vo.getId()));
        Integer exists = favoriteMapper.exists(user.getId(), vo.getId());
        vo.setFavorite(exists != null && exists > 0);
    }

    private void assertCanAccess(KgResource resource, AuthUserDetails user) {
        if (isPrincipal(user)) {
            return;
        }
        if (resource.getUploaderId() != null && resource.getUploaderId().equals(user.getId())) {
            return;
        }
        String visibility = resource.getVisibility();
        if (ResourceVisibility.PUBLIC.name().equalsIgnoreCase(visibility)) {
            return;
        }
        if (ResourceVisibility.CLASS_ONLY.name().equalsIgnoreCase(visibility) && user.getClassId() != null) {
            boolean inClass = classMapper.selectOptionsByResourceId(resource.getId()).stream()
                    .anyMatch(c -> user.getClassId().equals(c.getId()));
            if (inClass) {
                return;
            }
        }
        throw new BusinessException(403, "无权限访问该资源");
    }

    private void assertCanManage(KgResource resource, AuthUserDetails user) {
        if (isPrincipal(user) || resource.getUploaderId().equals(user.getId())) {
            return;
        }
        throw new BusinessException(403, "仅上传者或园长可修改资源");
    }

    private boolean isPrincipal(AuthUserDetails user) {
        return user.getRoles() != null && user.getRoles().stream().anyMatch(r -> "PRINCIPAL".equalsIgnoreCase(r));
    }

    private String normalizeVisibility(String visibility) {
        if (StringUtils.isBlank(visibility)) {
            return ResourceVisibility.PRIVATE.name();
        }
        String value = visibility.toUpperCase(Locale.ROOT);
        try {
            ResourceVisibility.valueOf(value);
        } catch (Exception ex) {
            throw new BusinessException("无效的可见性设置");
        }
        return value;
    }

    private List<Long> normalizeClassIdsForVisibility(List<Long> classIds, String visibility, AuthUserDetails currentUser) {
        if (!ResourceVisibility.CLASS_ONLY.name().equals(visibility)) {
            return classIds == null ? Collections.emptyList() : classIds;
        }

        if (!isPrincipal(currentUser)) {
            if (currentUser.getClassId() == null) {
                throw new BusinessException("当前账号未绑定班级，无法设置本班可见");
            }
            return Collections.singletonList(currentUser.getClassId());
        }

        if (classIds == null || classIds.isEmpty()) {
            throw new BusinessException("本班可见资源必须至少选择一个班级");
        }
        return classIds;
    }

    private SearchFilterDTO normalizeSearch(SearchFilterDTO filter) {
        SearchFilterDTO result = filter == null ? new SearchFilterDTO() : filter;
        if (result.getPageNo() == null || result.getPageNo() <= 0) {
            result.setPageNo(1);
        }
        if (result.getPageSize() == null || result.getPageSize() <= 0) {
            result.setPageSize(10);
        }
        if (result.getPageSize() > 50) {
            result.setPageSize(50);
        }
        List<String> allowedSort = Arrays.asList("created_at", "file_size", "activity_date", "title");
        if (StringUtils.isBlank(result.getSortBy()) || !allowedSort.contains(result.getSortBy())) {
            result.setSortBy("created_at");
        }
        if (StringUtils.isBlank(result.getSortOrder())) {
            result.setSortOrder("desc");
        }
        if (result.getFileTypes() != null) {
            result.setFileTypes(result.getFileTypes().stream().map(String::toUpperCase).collect(Collectors.toList()));
        }
        return result;
    }

    private List<Long> parseCsvIds(String csv) {
        if (StringUtils.isBlank(csv)) {
            return Collections.emptyList();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .map(Long::parseLong)
                .distinct()
                .collect(Collectors.toList());
    }

    private String buildObjectKey(String originalFilename) {
        String ext = "";
        if (StringUtils.isNotBlank(originalFilename) && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        return KEY_DATE.format(LocalDate.now()) + "/" + UUID.randomUUID().toString().replace("-", "") + ext;
    }

    private String buildTitle(String title, String originalFilename, int batchSize) {
        if (StringUtils.isNotBlank(title) && batchSize == 1) {
            return title;
        }
        if (StringUtils.isBlank(originalFilename)) {
            return "untitled";
        }
        return originalFilename;
    }

    private static class ResolvedUploadFields {
        private final List<Long> classIds;
        private final List<Long> themeIds;
        private final LocalDate activityDate;

        private ResolvedUploadFields(List<Long> classIds, List<Long> themeIds, LocalDate activityDate) {
            this.classIds = classIds;
            this.themeIds = themeIds;
            this.activityDate = activityDate;
        }

        private List<Long> getClassIds() {
            return classIds;
        }

        private List<Long> getThemeIds() {
            return themeIds;
        }

        private LocalDate getActivityDate() {
            return activityDate;
        }
    }
}
