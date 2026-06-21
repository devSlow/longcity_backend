package com.longcheng.langxi.model.vo;

import com.longcheng.langxi.model.entity.DictActivityType;
import com.longcheng.langxi.model.entity.Post;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Heritage365ResponseVO {
    private List<Post> posts;
    private List<DictActivityType> activityTypes;
}
