package com.hjc.kgms;

import com.hjc.kgms.common.PageResponse;
import com.hjc.kgms.exception.BusinessException;
import com.hjc.kgms.mapper.ClassMapper;
import com.hjc.kgms.mapper.FavoriteMapper;
import com.hjc.kgms.mapper.ResourceMapper;
import com.hjc.kgms.mapper.TagMapper;
import com.hjc.kgms.mapper.ThemeMapper;
import com.hjc.kgms.model.dto.SearchFilterDTO;
import com.hjc.kgms.model.entity.KgResource;
import com.hjc.kgms.model.vo.ResourceVO;
import com.hjc.kgms.security.AuthUserDetails;
import com.hjc.kgms.service.MetadataExtractService;
import com.hjc.kgms.service.impl.ResourceServiceImpl;
import com.hjc.kgms.storage.StorageManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceServiceImplTest {

    @Mock
    private ResourceMapper resourceMapper;
    @Mock
    private ClassMapper classMapper;
    @Mock
    private ThemeMapper themeMapper;
    @Mock
    private TagMapper tagMapper;
    @Mock
    private FavoriteMapper favoriteMapper;
    @Mock
    private MetadataExtractService metadataExtractService;
    @Mock
    private StorageManager storageManager;

    @InjectMocks
    private ResourceServiceImpl resourceService;

    @Test
    void shouldNormalizeSearchFilterBeforeQuery() {
        SearchFilterDTO filter = new SearchFilterDTO();
        filter.setPageNo(0);
        filter.setPageSize(1000);
        filter.setSortBy("drop_table");
        filter.setSortOrder(null);

        AuthUserDetails user = new AuthUserDetails(2L, "teacher_a", "", "李老师", 1L, 1, Collections.singletonList("TEACHER"));

        when(resourceMapper.search(any(), anyInt(), anyInt(), anyBoolean(), anyLong(), anyLong()))
                .thenReturn(Collections.emptyList());
        when(resourceMapper.countSearch(any(), anyBoolean(), anyLong(), anyLong())).thenReturn(0L);

        PageResponse<ResourceVO> page = resourceService.search(filter, user);
        Assertions.assertEquals(1, page.getPageNo());
        Assertions.assertEquals(50, page.getPageSize());

        ArgumentCaptor<SearchFilterDTO> captor = ArgumentCaptor.forClass(SearchFilterDTO.class);
        org.mockito.Mockito.verify(resourceMapper).search(captor.capture(), eq(0), eq(50), eq(false), eq(2L), eq(1L));
        Assertions.assertEquals("created_at", captor.getValue().getSortBy());
    }

    @Test
    void shouldDenyAccessToPrivateResourceFromOtherUser() {
        KgResource resource = new KgResource();
        resource.setId(10L);
        resource.setUploaderId(2L);
        resource.setVisibility("PRIVATE");

        when(resourceMapper.selectById(10L)).thenReturn(resource);

        AuthUserDetails user = new AuthUserDetails(3L, "teacher_b", "", "陈老师", 2L, 1, Collections.singletonList("TEACHER"));

        BusinessException ex = Assertions.assertThrows(BusinessException.class, () -> resourceService.getById(10L, user));
        Assertions.assertEquals(403, ex.getCode());
    }
}
