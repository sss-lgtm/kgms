package com.hjc.kgms.service;

import com.hjc.kgms.model.dto.ClassDTO;
import com.hjc.kgms.model.dto.TagDTO;
import com.hjc.kgms.model.dto.ThemeDTO;
import com.hjc.kgms.model.entity.KgClass;
import com.hjc.kgms.model.entity.KgTag;
import com.hjc.kgms.model.entity.KgTheme;

import java.util.List;

public interface DictionaryService {
    List<KgClass> listClasses();

    KgClass createClass(ClassDTO dto);

    KgClass updateClass(Long id, ClassDTO dto);

    void deleteClass(Long id);

    List<KgTheme> listThemes();

    KgTheme createTheme(ThemeDTO dto);

    KgTheme updateTheme(Long id, ThemeDTO dto);

    void deleteTheme(Long id);

    List<KgTag> listTags();

    KgTag createTag(TagDTO dto);

    KgTag updateTag(Long id, TagDTO dto);

    void deleteTag(Long id);
}
