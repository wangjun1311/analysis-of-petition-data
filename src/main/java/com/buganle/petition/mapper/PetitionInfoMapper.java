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


    /**
     * 加行锁查询待处理数据
     * 保证同一时间只有一个线程能获取这批数据
     */
    @Select("SELECT * FROM petition_info WHERE (status = #{status} or status is null) ORDER BY id ASC LIMIT #{batchSize}")
    List<PetitionInfo> selectUnHandledForUpdate(@Param("status") Integer status, @Param("batchSize") int batchSize);

    /**
     * 加行锁查询待处理数据
     * 保证同一时间只有一个线程能获取这批数据
     */
    @Update("UPDATE petition_info SET subject = #{subject} and appeal_l1 = #{appealL1} and appeal_l2 = #{appealL2} and focus_l1 = #{focusL1} and focus_l2 = #{focusL2} and status = 1 WHERE id = #{id}")
    List<PetitionInfo> updatePetitionInfo(PetitionInfo param);

    /**
     * 查询指定状态的数据总数
     */
    // long countByStatus(@Param("status") Integer status);
}
