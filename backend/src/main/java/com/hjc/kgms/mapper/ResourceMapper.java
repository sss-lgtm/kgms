package com.hjc.kgms.mapper;

import com.hjc.kgms.model.dto.SearchFilterDTO;
import com.hjc.kgms.model.entity.KgResource;
import com.hjc.kgms.model.vo.ResourceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ResourceMapper {
    int insert(KgResource entity);

    int update(KgResource entity);

    KgResource selectById(@Param("id") Long id);

    ResourceVO selectVoById(@Param("id") Long id);

    int deleteById(@Param("id") Long id);

    int deleteResourceClasses(@Param("resourceId") Long resourceId);

    int deleteResourceThemes(@Param("resourceId") Long resourceId);

    int deleteResourceTags(@Param("resourceId") Long resourceId);

    int insertResourceClass(@Param("resourceId") Long resourceId, @Param("classId") Long classId);

    int insertResourceTheme(@Param("resourceId") Long resourceId, @Param("themeId") Long themeId);

    int insertResourceTag(@Param("resourceId") Long resourceId, @Param("tagId") Long tagId);

    List<ResourceVO> search(@Param("f") SearchFilterDTO filter,
                            @Param("offset") Integer offset,
                            @Param("limit") Integer limit,
                            @Param("isPrincipal") Boolean isPrincipal,
                            @Param("currentUserId") Long currentUserId,
                            @Param("currentClassId") Long currentClassId);

    Long countSearch(@Param("f") SearchFilterDTO filter,
                     @Param("isPrincipal") Boolean isPrincipal,
                     @Param("currentUserId") Long currentUserId,
                     @Param("currentClassId") Long currentClassId);

    List<ResourceVO> selectRecent(@Param("limit") Integer limit,
                                  @Param("isPrincipal") Boolean isPrincipal,
                                  @Param("currentUserId") Long currentUserId,
                                  @Param("currentClassId") Long currentClassId);

    List<ResourceVO> selectFavorites(@Param("userId") Long userId,
                                     @Param("offset") Integer offset,
                                     @Param("limit") Integer limit,
                                     @Param("isPrincipal") Boolean isPrincipal,
                                     @Param("currentClassId") Long currentClassId);

    Long countFavorites(@Param("userId") Long userId,
                        @Param("isPrincipal") Boolean isPrincipal,
                        @Param("currentClassId") Long currentClassId);
}
