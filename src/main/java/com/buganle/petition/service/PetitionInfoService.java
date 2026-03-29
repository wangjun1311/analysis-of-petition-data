package com.buganle.petition.service;

import com.alibaba.fastjson.JSONObject;
import com.buganle.petition.entity.PetitionInfo;
import com.buganle.petition.mapper.PetitionInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * Author:WJ
 * Date:2026/3/12 16:37
 * Description:<>
 */
@Service
public class PetitionInfoService {


    @Resource
    private PetitionInfoMapper petitionInfoMapper;

    @Resource
    private OpenAIService openAIService;

    public int batchProcessUnHandledPetitions() {
        List<PetitionInfo> petitionInfoList = petitionInfoMapper.selectUnHandledForUpdate(0, 3);
        // 处理当前批数据
        for (PetitionInfo petition : petitionInfoList) {
            try {
                // 调用大模型解析（耗时操作，事务已提交，锁已释放）
                String llmResult = openAIService.analyzePetitionContent(petition.getContent());
                System.out.println(petition.getContent());
                System.out.println(llmResult);
                JSONObject analysisJson = JSONObject.parseObject(llmResult);

                // 5. 保存解析结果
                // petition.setSubject(analysisJson.getString("subject"));
                // petition.setAppealL1(analysisJson.getString("appeal_l1"));
                // petition.setAppealL2(analysisJson.getString("appeal_l2"));
                // petition.setFocusL1(analysisJson.getString("focus_l1"));
                // petition.setFocusL2(analysisJson.getString("focus_l2"));
                // petition.setComment(analysisJson.getString("comment"));
                petitionInfoMapper.updatePetitionInfo(petition);
                // System.out.println("问题大类:" + analysisJson.getString("问题大类"));
                // System.out.println("具体事由:" + analysisJson.getString("具体事由"));
                // System.out.println("涉及对象:" + analysisJson.getString("涉及对象"));
                // System.out.println("诉求类型:" + analysisJson.getString("诉求类型"));
            } catch (Exception e) {
                System.err.println("处理数据失败：" + petition.getId() + "，原因：" + e.getMessage());
            }
        }
        return petitionInfoList.size();
    }

    public String test() {
        try {
            String llmResult = openAIService.analyzePetitionContent("");
            return llmResult;
        } catch (Exception e) {
            System.err.println("调用大模型失败，原因：" + e.getMessage());
        }
        return null;
    }


}
