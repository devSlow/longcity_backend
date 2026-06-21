package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.PostMapper;
import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.dto.PostQueryDTO;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.model.enums.ReviewStatusEnum;
import com.longcheng.langxi.service.AccountService;
import com.longcheng.langxi.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final AccountService accountService;

    @Override
    public IPage<Post> pageQuery(PostQueryDTO dto) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (dto.getAccountType() != null) {
            wrapper.eq(Post::getAccountType, normalizeAccountType(dto.getAccountType()));
        }
        if (dto.getAccountId() != null) {
            wrapper.eq(Post::getAccountId, dto.getAccountId());
        }
        if (dto.getCategory() != null) {
            wrapper.eq(Post::getCategory, dto.getCategory());
        }
        if (dto.getActivityType() != null) {
            wrapper.eq(Post::getActivityType, dto.getActivityType());
        }
        if (dto.getActivityTypeCode() != null) {
            wrapper.eq(Post::getActivityTypeCode, dto.getActivityTypeCode());
        }
        if (dto.getDate() != null) {
            wrapper.eq(Post::getActivityDate, dto.getDate());
        }
        if (dto.getReviewStatus() != null) {
            wrapper.eq(Post::getReviewStatus, dto.getReviewStatus());
        }
        if (dto.getFireworkLevel() != null) {
            wrapper.eq(Post::getFireworkLevel, dto.getFireworkLevel());
        }
        if (dto.getKeyword() != null) {
            wrapper.and(w -> w.like(Post::getTitle, dto.getKeyword())
                    .or().like(Post::getContent, dto.getKeyword()));
        }
        if (dto.getTag() != null && !dto.getTag().trim().isEmpty()) {
            String tag = dto.getTag().trim();
            Boolean hasVenue = parseHasVenue(tag);
            String fireworkLevel = extractFireworkLevel(tag);
            wrapper.and(w -> {
                w.eq(Post::getCategory, tag)
                        .or().eq(Post::getActivityType, tag)
                        .or().apply("DATE_FORMAT(date, '%Y-%m-%d') = {0}", tag);
                if (!fireworkLevel.equals(tag)) {
                    w.or().eq(Post::getFireworkLevel, fireworkLevel);
                }
                if (hasVenue != null) {
                    w.or().eq(Post::getHasVenue, hasVenue);
                }
            });
        }
        wrapper.orderByDesc(Post::getActivityDate, Post::getStartTime);

        Page<Post> page = Page.of(dto.getPage() != null ? dto.getPage() : 1,
                dto.getSize() != null ? dto.getSize() : 20);
        return page(page, wrapper);
    }

    @Override
    public Post createPost(PostCreateDTO dto) {
        return createPost(dto, false);
    }

    @Override
    public Post createPost(PostCreateDTO dto, boolean autoApprove) {
        Post post = new Post();
        Account account = accountService.getById(dto.getAccountId());
        if (account == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        post.setId(UUID.randomUUID().toString().replace("-", ""));
        post.setAccountId(dto.getAccountId());
        post.setTeamName(account.getName());
        post.setAccountType(account.getAccountType());
        post.setCategory(resolveCategory(dto.getCategory(), account.getCategory()));
        post.setTitle(dto.getTitle());
        post.setActivityType(dto.getActivityType());
        post.setActivityTypeCode(resolveActivityTypeCode(dto.getActivityTypeCode(), dto.getActivityType()));
        post.setActivityDate(dto.getActivityDate());
        post.setStartTime(dto.getStartTime());
        post.setEndTime(dto.getEndTime());
        post.setHasVenue(dto.getHasVenue());
        post.setFireworkLevel(dto.getFireworkLevel());
        post.setCountry(dto.getCountry() != null ? dto.getCountry() : "中国");
        post.setProvince(dto.getProvince() != null ? dto.getProvince() : "安徽省");
        post.setCity(resolveCityCounty(dto.getCity(), dto.getCounty()));
        post.setCounty(dto.getCounty() != null ? dto.getCounty() : "郎溪县");
        post.setTown(defaultString(dto.getTown()));
        post.setAddressDetail(defaultString(dto.getAddressDetail()));
        post.setLat(dto.getLat());
        post.setLng(dto.getLng());
        post.setInteractionTags(toJsonArray(dto.getInteractionTags()));
        post.setContent(defaultString(dto.getContent()));
        post.setReviewStatus(autoApprove ? ReviewStatusEnum.approved.getValue() : ReviewStatusEnum.pending.getValue());
        post.setPinned(false);
        post.setLikeCount(0);
        post.setShareCount(0);
        save(post);
        return post;
    }

    @Override
    public Post updatePost(String id, PostCreateDTO dto) {
        return updatePost(id, dto, false);
    }

    @Override
    public Post updatePost(String id, PostCreateDTO dto, boolean autoApprove) {
        Post post = getById(id);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        String accountId = dto.getAccountId() != null ? dto.getAccountId() : post.getAccountId();
        Account account = accountService.getById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        post.setAccountId(accountId);
        post.setTeamName(account.getName());
        post.setAccountType(account.getAccountType());
        post.setCategory(resolveCategory(dto.getCategory(), account.getCategory()));
        if (dto.getTitle() != null) {
            post.setTitle(dto.getTitle());
        }
        if (dto.getActivityType() != null) {
            post.setActivityType(dto.getActivityType());
        }
        if (dto.getActivityTypeCode() != null || dto.getActivityType() != null) {
            post.setActivityTypeCode(resolveActivityTypeCode(dto.getActivityTypeCode(), dto.getActivityType()));
        }
        if (dto.getActivityDate() != null) {
            post.setActivityDate(dto.getActivityDate());
        }
        if (dto.getStartTime() != null) {
            post.setStartTime(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            post.setEndTime(dto.getEndTime());
        }
        if (dto.getHasVenue() != null) {
            post.setHasVenue(dto.getHasVenue());
        }
        if (dto.getFireworkLevel() != null) {
            post.setFireworkLevel(dto.getFireworkLevel());
        }
        if (dto.getCountry() != null) {
            post.setCountry(dto.getCountry());
        }
        if (dto.getProvince() != null) {
            post.setProvince(dto.getProvince());
        }
        post.setCity(resolveCityCounty(dto.getCity(), dto.getCounty()));
        if (dto.getTown() != null) {
            post.setTown(defaultString(dto.getTown()));
        }
        if (dto.getAddressDetail() != null) {
            post.setAddressDetail(defaultString(dto.getAddressDetail()));
        }
        if (dto.getLat() != null) {
            post.setLat(dto.getLat());
        }
        if (dto.getLng() != null) {
            post.setLng(dto.getLng());
        }
        if (dto.getInteractionTags() != null) {
            post.setInteractionTags(toJsonArray(dto.getInteractionTags()));
        }
        if (dto.getContent() != null) {
            post.setContent(defaultString(dto.getContent()));
        }
        post.setReviewStatus(autoApprove ? ReviewStatusEnum.approved.getValue() : ReviewStatusEnum.pending.getValue());
        updateById(post);
        return post;
    }

    @Override
    public Post incrementShare(String id) {
        Post post = getById(id);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .setSql("share_count = COALESCE(share_count, 0) + 1");
        update(updateWrapper);
        return getById(id);
    }

    private String resolveCityCounty(String city, String county) {
        if (city != null && !city.trim().isEmpty()) {
            return city.trim();
        }
        return county != null && !county.trim().isEmpty() ? county.trim() : "郎溪县";
    }

    private String defaultString(String value) {
        return value != null ? value : "";
    }

    private String resolveCategory(String postCategory, String accountCategory) {
        if (postCategory != null && !postCategory.trim().isEmpty()) {
            return postCategory.trim();
        }
        return accountCategory != null ? accountCategory : "";
    }

    private String extractFireworkLevel(String tag) {
        if (tag != null && tag.startsWith("烟花等级：")) {
            return tag.substring("烟花等级：".length()).trim();
        }
        return tag;
    }

    private Boolean parseHasVenue(String tag) {
        if ("有功场".equals(tag)) {
            return true;
        }
        if ("无功场".equals(tag)) {
            return false;
        }
        return null;
    }

    private String normalizeAccountType(String accountType) {
        if ("dragon".equals(accountType)) {
            return "龙灯";
        }
        if ("horse".equals(accountType)) {
            return "马灯";
        }
        if ("lion_boat".equals(accountType)) {
            return "狮船";
        }
        if ("opera".equals(accountType)) {
            return "戏曲";
        }
        return accountType;
    }

    private String toJsonArray(List<String> values) {
        if (values == null) {
            return "[]";
        }
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append('"').append(values.get(i).replace("\\", "\\\\").replace("\"", "\\\"")).append('"');
        }
        return builder.append(']').toString();
    }

    private String resolveActivityTypeCode(String code, String name) {
        if (code != null && !code.trim().isEmpty()) {
            return code.trim();
        }
        if ("出灯安排".equals(name)) {
            return "show_plan";
        }
        if ("爱心公益".equals(name)) {
            return "charity";
        }
        if ("点光请神".equals(name)) {
            return "ritual_open";
        }
        if ("圆灯送神".equals(name)) {
            return "ritual_close";
        }
        return "custom";
    }

    @Override
    public List<Post> listApprovedByDate(LocalDate date) {
        return list(new LambdaQueryWrapper<Post>()
                .eq(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .eq(Post::getActivityDate, date)
                .orderByDesc(Post::getStartTime));
    }

    @Override
    public List<Post> listApprovedByMonth(int year, int month) {
        return list(new LambdaQueryWrapper<Post>()
                .eq(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .apply("YEAR(date) = {0}", year)
                .apply("MONTH(date) = {0}", month)
                .orderByDesc(Post::getActivityDate, Post::getStartTime));
    }

    @Override
    public List<Post> listApprovedByYear(int year) {
        return list(new LambdaQueryWrapper<Post>()
                .eq(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .apply("YEAR(date) = {0}", year)
                .orderByDesc(Post::getActivityDate, Post::getStartTime));
    }

    @Override
    public List<Post> listApprovedByAccountTypeAndActivityType(String accountType, String activityType) {
        return list(new LambdaQueryWrapper<Post>()
                .eq(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .eq(Post::getActivityType, activityType)
                .eq(Post::getAccountType, accountType)
                .orderByDesc(Post::getActivityDate, Post::getStartTime));
    }

    @Override
    public List<Post> listApprovedByAccountTypesAndActivityType(List<String> accountTypes, String activityType) {
        return list(new LambdaQueryWrapper<Post>()
                .eq(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .eq(Post::getActivityType, activityType)
                .in(Post::getAccountType, accountTypes)
                .orderByDesc(Post::getActivityDate, Post::getStartTime));
    }

    @Override
    public long countApprovedByMonth(int year, int month) {
        return baseMapper.countByMonth(year, month);
    }

    @Override
    public long countApprovedByYear(int year) {
        return baseMapper.countByYear(year);
    }

    @Override
    public LocalDate findLastRitualDate(String accountId, String activityType) {
        return baseMapper.findLastRitualDate(accountId, activityType);
    }

    @Override
    public void approve(String id) {
        lambdaUpdate().eq(Post::getId, id)
                .set(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .update();
    }

    @Override
    public void reject(String id) {
        lambdaUpdate().eq(Post::getId, id)
                .set(Post::getReviewStatus, ReviewStatusEnum.rejected.getValue())
                .update();
    }

    @Override
    public void takedown(String id) {
        lambdaUpdate().eq(Post::getId, id)
                .set(Post::getReviewStatus, ReviewStatusEnum.takedown.getValue())
                .update();
    }

    @Override
    public void restore(String id) {
        lambdaUpdate().eq(Post::getId, id)
                .set(Post::getReviewStatus, ReviewStatusEnum.approved.getValue())
                .update();
    }
}
