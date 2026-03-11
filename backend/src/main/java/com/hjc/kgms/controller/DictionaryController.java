package com.hjc.kgms.controller;

import com.hjc.kgms.common.ApiResponse;
import com.hjc.kgms.model.dto.ClassDTO;
import com.hjc.kgms.model.dto.TagDTO;
import com.hjc.kgms.model.dto.ThemeDTO;
import com.hjc.kgms.model.entity.KgClass;
import com.hjc.kgms.model.entity.KgTag;
import com.hjc.kgms.model.entity.KgTheme;
import com.hjc.kgms.service.DictionaryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DictionaryController {

    private final DictionaryService dictionaryService;

    public DictionaryController(DictionaryService dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    @GetMapping("/classes")
    public ApiResponse<List<KgClass>> listClasses() {
        return ApiResponse.ok(dictionaryService.listClasses());
    }

    @PostMapping("/classes")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<KgClass> createClass(@Validated @RequestBody ClassDTO dto) {
        return ApiResponse.ok(dictionaryService.createClass(dto));
    }

    @PutMapping("/classes/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<KgClass> updateClass(@PathVariable Long id, @Validated @RequestBody ClassDTO dto) {
        return ApiResponse.ok(dictionaryService.updateClass(id, dto));
    }

    @DeleteMapping("/classes/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<Void> deleteClass(@PathVariable Long id) {
        dictionaryService.deleteClass(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/themes")
    public ApiResponse<List<KgTheme>> listThemes() {
        return ApiResponse.ok(dictionaryService.listThemes());
    }

    @PostMapping("/themes")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<KgTheme> createTheme(@Validated @RequestBody ThemeDTO dto) {
        return ApiResponse.ok(dictionaryService.createTheme(dto));
    }

    @PutMapping("/themes/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<KgTheme> updateTheme(@PathVariable Long id, @Validated @RequestBody ThemeDTO dto) {
        return ApiResponse.ok(dictionaryService.updateTheme(id, dto));
    }

    @DeleteMapping("/themes/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<Void> deleteTheme(@PathVariable Long id) {
        dictionaryService.deleteTheme(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/tags")
    public ApiResponse<List<KgTag>> listTags() {
        return ApiResponse.ok(dictionaryService.listTags());
    }

    @PostMapping("/tags")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<KgTag> createTag(@Validated @RequestBody TagDTO dto) {
        return ApiResponse.ok(dictionaryService.createTag(dto));
    }

    @PutMapping("/tags/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<KgTag> updateTag(@PathVariable Long id, @Validated @RequestBody TagDTO dto) {
        return ApiResponse.ok(dictionaryService.updateTag(id, dto));
    }

    @DeleteMapping("/tags/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ApiResponse<Void> deleteTag(@PathVariable Long id) {
        dictionaryService.deleteTag(id);
        return ApiResponse.ok("删除成功", null);
    }
}
