package com.yin.music.model.request;

import lombok.Data;

@Data
public class AiReviewRequest {

    private Boolean approved;
    private String note;
}
