package com.hjc.kgms.service.impl;

import com.hjc.kgms.exception.BusinessException;
import com.hjc.kgms.mapper.ClassMapper;
import com.hjc.kgms.mapper.TagMapper;
import com.hjc.kgms.mapper.ThemeMapper;
import com.hjc.kgms.model.dto.ClassDTO;
import com.hjc.kgms.model.dto.TagDTO;
import com.hjc.kgms.model.dto.ThemeDTO;
import com.hjc.kgms.model.entity.KgClass;
import com.hjc.kgms.model.entity.KgTag;
import com.hjc.kgms.model.entity.KgTheme;
import com.hjc.kgms.service.DictionaryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DictionaryServiceImpl implements DictionaryService {

    private final ClassMapper classMapper;
    private final ThemeMapper themeMapper;
    private final TagMapper tagMapper;

    public DictionaryServiceImpl(ClassMapper classMapper, ThemeMapper themeMapper, TagMapper tagMapper) {
        this.classMapper = classMapper;
        this.themeMapper = themeMapper;
        this.tagMapper = tagMapper;
    }

    @Override
    public List<KgClass> listClasses() {
        return classMapper.selectAll();
    }

    @Override
    public KgClass createClass(ClassDTO dto) {
        KgClass entity = new KgClass();
        entity.setClassName(dto.getClassName());
        entity.setGrade(dto.getGrade());
        entity.setDescription(dto.getDescription());
        classMapper.insert(entity);
        return classMapper.selectById(entity.getId());
    }

    @Override
    public KgClass updateClass(Long id, ClassDTO dto) {
        KgClass exists = classMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException(404, "班级不存在");
        }
        exists.setClassName(dto.getClassName());
        exists.setGrade(dto.getGrade());
        exists.setDescription(dto.getDescription());
        classMapper.update(exists);
        return classMapper.selectById(id);
    }

    @Override
    public void deleteClass(Long id) {
        classMapper.deleteById(id);
    }

    @Override
    public List<KgTheme> listThemes() {
        return themeMapper.selectAll();
    }

    @Override
    public KgTheme createTheme(ThemeDTO dto) {
        KgTheme entity = new KgTheme();
        entity.setThemeName(dto.getThemeName());
        entity.setDescription(dto.getDescription());
        themeMapper.insert(entity);
        return themeMapper.selectById(entity.getId());
    }

    @Override
    public KgTheme updateTheme(Long id, ThemeDTO dto) {
        KgTheme exists = themeMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException(404, "主题不存在");
        }
        exists.setThemeName(dto.getThemeName());
        exists.setDescription(dto.getDescription());
        themeMapper.update(exists);
        return themeMapper.selectById(id);
    }

    @Override
    public void deleteTheme(Long id) {
        themeMapper.deleteById(id);
    }

    @Override
    public List<KgTag> listTags() {
        return tagMapper.selectAll();
    }

    @Override
    public KgTag createTag(TagDTO dto) {
        KgTag entity = new KgTag();
        entity.setTagName(dto.getTagName());
        tagMapper.insert(entity);
        return tagMapper.selectById(entity.getId());
    }

    @Override
    public KgTag updateTag(Long id, TagDTO dto) {
        KgTag exists = tagMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException(404, "标签不存在");
        }
        exists.setTagName(dto.getTagName());
        tagMapper.update(exists);
        return tagMapper.selectById(id);
    }

    @Override
    public void deleteTag(Long id) {
        tagMapper.deleteById(id);
    }
}
