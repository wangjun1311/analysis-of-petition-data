package com.buganle.petition.service;

import com.buganle.petition.constant.*;
import com.buganle.petition.entity.PetitionCleanResult;
import com.buganle.petition.entity.RawPetitionData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Author:WJ
 * Date:2026/3/26 11:22
 * Description:<>
 */
@Service
public class PetitionCleaningService {

    @Autowired
    private OpenAIService llmClient;


}
