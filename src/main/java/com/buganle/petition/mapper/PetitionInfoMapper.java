package com.buganle.petition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.buganle.petition.entity.PetitionInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * Author:WJ
 * Date:2026/3/12 16:35
 * Description:<>
 */
@Mapper
public interface PetitionInfoMapper extends BaseMapper<PetitionInfo> {

    @Select("SELECT count(*) FROM petition_info WHERE (status1 = 0 or status1 is null) and number like 'JW%'")
    int countUnHandledSubject();
    @Select("SELECT * FROM petition_info WHERE (status1 = 0 or status1 is null) and number like 'JW%' ORDER BY id ASC LIMIT #{batchSize}")
    List<PetitionInfo> selectUnHandledSubject(@Param("batchSize") int batchSize);
    @Update("UPDATE petition_info SET subject = #{subject}, status1 = 1 WHERE id = #{id}")
    int updatePetitionSubject(PetitionInfo param);
    @Update("UPDATE petition_info SET status1 = 2 WHERE id = #{id}")
    int updatePetitionSubjectStatus(PetitionInfo param);

    @Select("SELECT count(*) FROM petition_info WHERE (status2 = 0 or status2 is null) and number like 'JW%' ")
    int countUnHandledAppeal();
    @Select("SELECT * FROM petition_info WHERE (status2 = 0 or status2 is null) and number like 'JW%' ORDER BY id ASC LIMIT #{batchSize}")
    List<PetitionInfo> selectUnHandledAppeal(@Param("batchSize") int batchSize);
    @Update("UPDATE petition_info SET appeal_l1 = #{appealL1}, appeal_l2 = #{appealL2}, appeal_l3 = #{appealL3}, status2 = 1 WHERE id = #{id}")
    int updatePetitionAppeal(PetitionInfo param);
    @Update("UPDATE petition_info SET status2 = 2 WHERE id = #{id}")
    int updatePetitionAppealStatus(PetitionInfo param);

    @Select("SELECT count(*) FROM petition_info WHERE (status3 = 0 or status3 is null) and number like 'JW%'")
    int countUnHandledFocus();
    @Select("SELECT * FROM petition_info WHERE (status3 = 0 or status3 is null) and number like 'JW%' ORDER BY id ASC LIMIT #{batchSize}")
    List<PetitionInfo> selectUnHandledFocus(@Param("batchSize") int batchSize);
    @Update("UPDATE petition_info SET focus_l1 = #{focusL1}, focus_l2 = #{focusL2}, focus_l3 = #{focusL3}, status3 = 1 WHERE id = #{id}")
    int updatePetitionFocus(PetitionInfo param);
    @Update("UPDATE petition_info SET status3 = 2 WHERE id = #{id}")
    int updatePetitionFocusStatus(PetitionInfo param);


    /**
     * 查询指定状态的数据总数
     */
    // long countByStatus(@Param("status") Integer status);

    /**
     * 分页查询信访数据列表（支持多条件筛选）
     * @param page 分页参数
     * @param params 查询参数 Map
     * @return 分页结果
     */
    IPage<PetitionInfo> selectPetitionList(Page<PetitionInfo> page, @Param("params") Map<String, Object> params);

    /**
     * 根据 ID 查询详情
     * @param id 主键 ID
     * @return 信访信息
     */
    @Select("SELECT * FROM petition_info WHERE id = #{id}")
    PetitionInfo selectById(@Param("id") Long id);

    /**
     * 更新信访数据（全字段）
     * @param petitionInfo 信访信息
     * @return 影响行数
     */
    @Update("UPDATE petition_info SET " +
            "subject = #{subject}, appeal_l1 = #{appealL1}, appeal_l2 = #{appealL2}, appeal_l3 = #{appealL3}, " +
            "focus_l1 = #{focusL1}, focus_l2 = #{focusL2}, focus_l3 = #{focusL3}, " +
            "status1 = 3, status2 = 3, status3 = 3 " +
            "WHERE id = #{id}")
    int updatePetition(PetitionInfo petitionInfo);

    /**
     * 删除信访数据
     * @param id 主键 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM petition_info WHERE id = #{id}")
    int deletePetition(@Param("id") Long id);
}
