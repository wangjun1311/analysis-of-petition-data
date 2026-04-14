package com.buganle.petition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.buganle.petition.entity.PetitionInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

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
}
