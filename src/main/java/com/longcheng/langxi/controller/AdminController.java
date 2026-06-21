package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.exception.BusinessException;
import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.common.result.ResultCodeEnum;
import com.longcheng.langxi.config.AdminAccessInterceptor;
import com.longcheng.langxi.config.JwtTokenService;
import com.longcheng.langxi.model.dto.AccountQueryDTO;
import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.model.entity.AppVersionRelease;
import com.longcheng.langxi.model.entity.Ad;
import com.longcheng.langxi.model.entity.AdminLog;
import com.longcheng.langxi.model.entity.DragonSkillCategory;
import com.longcheng.langxi.model.entity.DictSubtitle;
import com.longcheng.langxi.model.entity.FireworkLevel;
import com.longcheng.langxi.model.entity.InteractionTag;
import com.longcheng.langxi.model.entity.AccountCategory;
import com.longcheng.langxi.model.entity.Notice;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.model.entity.PostMedia;
import com.longcheng.langxi.model.entity.PostReviewLog;
import com.longcheng.langxi.model.entity.SysUser;
import com.longcheng.langxi.service.AccountCategoryService;
import com.longcheng.langxi.service.AccountService;
import com.longcheng.langxi.service.AppVersionReleaseService;
import com.longcheng.langxi.service.AdService;
import com.longcheng.langxi.service.AdminLogService;
import com.longcheng.langxi.service.DragonSkillCategoryService;
import com.longcheng.langxi.service.DictSubtitleService;
import com.longcheng.langxi.service.FireworkLevelService;
import com.longcheng.langxi.service.InteractionTagService;
import com.longcheng.langxi.service.NoticeService;
import com.longcheng.langxi.service.PostMediaService;
import com.longcheng.langxi.service.PostReviewLogService;
import com.longcheng.langxi.service.PostService;
import com.longcheng.langxi.service.RitualService;
import com.longcheng.langxi.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.jsonwebtoken.JwtException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "后台管理接口", description = "后台账号、公告、轮播图、审核、日志等管理接口")
public class AdminController {

    private static final Pattern MD5_PATTERN = Pattern.compile("^[a-fA-F0-9]{32}$");

    private final AccountService accountService;
    private final AppVersionReleaseService appVersionReleaseService;
    private final AdService adService;
    private final PostService postService;
    private final RitualService ritualService;
    private final AdminLogService adminLogService;
    private final NoticeService noticeService;
    private final FireworkLevelService fireworkLevelService;
    private final InteractionTagService interactionTagService;
    private final AccountCategoryService accountCategoryService;
    private final DragonSkillCategoryService dragonSkillCategoryService;
    private final DictSubtitleService dictSubtitleService;
    private final PostReviewLogService postReviewLogService;
    private final PostMediaService postMediaService;
    private final SysUserService sysUserService;
    private final JwtTokenService jwtTokenService;

    @GetMapping("/accounts")
    @Operation(summary = "获取后台账号列表")
    public Result<?> listAccounts(AccountQueryDTO dto, HttpServletRequest request) {
        dto = dto != null ? dto : new AccountQueryDTO();
        SysUser currentUser = requireCurrentUser(request);
        if (!isAdmin(currentUser)) {
            return Result.success(buildOwnAccountPage(currentUser, dto));
        }
        if (dto.getPage() != null) {
            return Result.success(accountService.pageQuery(dto));
        }
        return Result.success(accountService.list());
    }

    @PostMapping("/accounts")
    @Operation(summary = "创建后台账号")
    public Result<?> createAccount(@RequestBody com.longcheng.langxi.model.dto.AccountCreateDTO dto,
                                   HttpServletRequest request) {
        requireAdmin(request);
        Account account = new Account();
        account.setId(dto.getId());
        account.setName(dto.getName());
        account.setAccountType(normalizeAccountType(dto.getAccountType()));
        account.setCategory(dto.getCategory());
        account.setSlogan(dto.getSlogan());
        account.setAvatar(dto.getAvatar());
        account.setCoverImage(dto.getCoverImage());
        account.setDescription(dto.getDescription());
        accountService.save(account);
        return Result.success(account);
    }

    @PatchMapping("/accounts/{id}")
    @Operation(summary = "更新后台账号")
    public Result<?> updateAccount(@PathVariable String id,
                                   @RequestBody com.longcheng.langxi.model.dto.AccountCreateDTO dto,
                                   HttpServletRequest request) {
        SysUser currentUser = requireCurrentUser(request);
        ensureOwnTeamOrAdmin(currentUser, id);
        Account account = accountService.getById(id);
        if (account == null) {
            return Result.fail("账号不存在");
        }
        if (dto.getName() != null) account.setName(dto.getName());
        if (dto.getAccountType() != null) account.setAccountType(normalizeAccountType(dto.getAccountType()));
        if (dto.getCategory() != null) account.setCategory(dto.getCategory());
        if (dto.getSlogan() != null) account.setSlogan(dto.getSlogan());
        if (dto.getAvatar() != null) account.setAvatar(dto.getAvatar());
        if (dto.getCoverImage() != null) account.setCoverImage(dto.getCoverImage());
        if (dto.getDescription() != null) account.setDescription(dto.getDescription());
        accountService.updateById(account);
        return Result.success(account);
    }

    @DeleteMapping("/accounts/{id}")
    @Operation(summary = "删除后台账号")
    public Result<?> deleteAccount(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        accountService.removeById(id);
        return Result.success();
    }

    @PatchMapping("/accounts/{id}/category")
    @Operation(summary = "设置账号分类")
    public Result<?> setCategory(@PathVariable String id, @RequestBody String category, HttpServletRequest request) {
        requireAdmin(request);
        accountService.updateCategory(id, category);
        return Result.success();
    }

    @GetMapping("/reviews")
    @Operation(summary = "获取审核列表")
    public Result<?> listReviews(@RequestParam(defaultValue = "pending") String status,
                                 @RequestParam(required = false) Integer page,
                                 @RequestParam(required = false) Integer size,
                                 @RequestParam(required = false) String accountType,
                                  @RequestParam(required = false) String fireworkLevel,
                                 @RequestParam(required = false) String keyword,
                                 HttpServletRequest request) {
        SysUser currentUser = requireCurrentUser(request);
        com.longcheng.langxi.model.dto.PostQueryDTO dto = new com.longcheng.langxi.model.dto.PostQueryDTO();
        dto.setReviewStatus(status);
        dto.setPage(page != null ? page : 1);
        dto.setSize(size != null ? size : 20);
        dto.setAccountType(accountType);
        dto.setFireworkLevel(fireworkLevel);
        dto.setKeyword(keyword);
        if (!isAdmin(currentUser)) {
            dto.setAccountId(currentUser.getTeamId());
        }
        return Result.success(postService.pageQuery(dto));
    }

    @PatchMapping("/posts/{id}/approve")
    @Operation(summary = "审核通过帖子")
    public Result<Void> approve(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        postService.approve(id);
        return Result.success();
    }

    @PatchMapping("/posts/{id}/reject")
    @Operation(summary = "驳回帖子")
    public Result<Void> reject(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        postService.reject(id);
        return Result.success();
    }

    @PatchMapping("/posts/{id}/takedown")
    @Operation(summary = "下架帖子")
    public Result<Void> takedown(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        postService.takedown(id);
        return Result.success();
    }

    @PatchMapping("/posts/{id}/restore")
    @Operation(summary = "恢复帖子")
    public Result<Void> restore(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        postService.restore(id);
        return Result.success();
    }

    @DeleteMapping("/posts/{id}")
    @Operation(summary = "删除帖子")
    public Result<Void> delete(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        postService.removeById(id);
        return Result.success();
    }

    @PostMapping("/delegate-post")
    @Operation(summary = "管理员代发帖子")
    public Result<Post> delegatePost(@Valid @RequestBody PostCreateDTO dto) {
        if ("点光请神".equals(dto.getActivityType()) || "圆灯送神".equals(dto.getActivityType())) {
            try {
                return Result.success(postService.createPost(dto, true));
            } catch (BusinessException | IllegalArgumentException e) {
                return Result.fail(e.getMessage());
            }
        }
        return Result.success(postService.createPost(dto, true));
    }

    @GetMapping("/logs")
    @Operation(summary = "获取操作日志")
    public Result<?> listLogs(@RequestParam(required = false) Integer page,
                              @RequestParam(required = false) Integer size,
                              HttpServletRequest request) {
        requireAdmin(request);
        if (page != null && size != null) {
            return Result.success(adminLogService.pageQuery(page, size));
        }
        return Result.success(adminLogService.list());
    }

    @PostMapping("/log")
    @Operation(summary = "记录操作日志")
    public Result<?> createLog(@RequestBody LogRequest request, HttpServletRequest httpRequest) {
        String ipAddress = getClientIp(httpRequest);
        adminLogService.log(request.getAdminId(), request.getOperatorName(), request.getAction(), ipAddress);
        return Result.success();
    }

    @Data
    public static class LogRequest {
        private String adminId;
        private String operatorName;
        private String action;
    }

    @GetMapping("/notices")
    @Operation(summary = "获取公告管理列表")
    public Result<?> listNotices(@RequestParam(required = false) Integer page,
                                 @RequestParam(required = false) Integer size,
                                 @RequestParam(required = false) String status,
                                 HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(noticeService.pageQuery(page, size, status));
    }

    @PostMapping("/notices")
    @Operation(summary = "创建公告")
    public Result<Notice> createNotice(@RequestBody Notice notice, HttpServletRequest request) {
        requireAdmin(request);
        notice.setStatus("published");
        if (notice.getPublishedAt() == null) {
            notice.setPublishedAt(LocalDateTime.now());
        }
        notice.setOfflineAt(null);
        notice.setDeletedAt(null);
        noticeService.save(notice);
        return Result.success(notice);
    }

    @PatchMapping("/notices/{id}")
    @Operation(summary = "更新公告")
    public Result<Notice> updateNotice(@PathVariable String id, @RequestBody Notice notice, HttpServletRequest request) {
        requireAdmin(request);
        Notice existing = noticeService.getById(id);
        if (existing == null) {
            return Result.fail("公告不存在");
        }
        if (notice.getTitle() != null) existing.setTitle(notice.getTitle());
        if (notice.getContent() != null) existing.setContent(notice.getContent());
        if (notice.getStatus() != null) existing.setStatus(notice.getStatus());
        if (notice.getIsUrgent() != null) existing.setIsUrgent(notice.getIsUrgent());
        if (notice.getNavAddress() != null) existing.setNavAddress(notice.getNavAddress());
        if (notice.getNavLabel() != null) existing.setNavLabel(notice.getNavLabel());
        if (notice.getLng() != null) existing.setLng(notice.getLng());
        if (notice.getLat() != null) existing.setLat(notice.getLat());
        if (notice.getImageUrlsJson() != null) existing.setImageUrlsJson(notice.getImageUrlsJson());
        if (notice.getAttachmentsJson() != null) existing.setAttachmentsJson(notice.getAttachmentsJson());
        if (notice.getSortOrder() != null) existing.setSortOrder(notice.getSortOrder());
        noticeService.updateById(existing);
        return Result.success(existing);
    }

    @PatchMapping("/notices/{id}/publish")
    @Operation(summary = "发布公告")
    public Result<Void> publishNotice(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        noticeService.publish(id);
        return Result.success();
    }

    @PatchMapping("/notices/{id}/offline")
    @Operation(summary = "下架公告")
    public Result<Void> offlineNotice(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        noticeService.offline(id);
        return Result.success();
    }

    @DeleteMapping("/notices/{id}")
    @Operation(summary = "删除公告")
    public Result<Void> deleteNotice(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        Notice notice = noticeService.getById(id);
        if (notice != null) {
            notice.setDeletedAt(java.time.LocalDateTime.now());
            notice.setStatus("deleted");
            noticeService.updateById(notice);
        }
        return Result.success();
    }

    @GetMapping("/firework-levels")
    @Operation(summary = "获取烟花等级管理列表")
    public Result<List<FireworkLevel>> listFireworkLevels(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(fireworkLevelService.list());
    }

    @PostMapping("/firework-levels")
    @Operation(summary = "创建烟花等级")
    public Result<FireworkLevel> createFireworkLevel(@RequestBody FireworkLevel fireworkLevel,
                                                     HttpServletRequest request) {
        requireAdmin(request);
        fireworkLevelService.save(fireworkLevel);
        return Result.success(fireworkLevel);
    }

    @PatchMapping("/firework-levels/{id}")
    @Operation(summary = "更新烟花等级")
    public Result<FireworkLevel> updateFireworkLevel(@PathVariable String id,
                                                     @RequestBody FireworkLevel fireworkLevel,
                                                     HttpServletRequest request) {
        requireAdmin(request);
        FireworkLevel existing = fireworkLevelService.getById(id);
        if (existing == null) {
            return Result.fail("烟花等级不存在");
        }
        if (fireworkLevel.getName() != null) existing.setName(fireworkLevel.getName());
        if (fireworkLevel.getAdminOnly() != null) existing.setAdminOnly(fireworkLevel.getAdminOnly());
        if (fireworkLevel.getSortOrder() != null) existing.setSortOrder(fireworkLevel.getSortOrder());
        if (fireworkLevel.getEnabled() != null) existing.setEnabled(fireworkLevel.getEnabled());
        fireworkLevelService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/firework-levels/{id}")
    @Operation(summary = "删除烟花等级")
    public Result<Void> deleteFireworkLevel(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        fireworkLevelService.removeById(id);
        return Result.success();
    }

    @GetMapping("/interaction-tags")
    @Operation(summary = "获取互动标签管理列表")
    public Result<List<InteractionTag>> listInteractionTags(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(interactionTagService.list());
    }

    @PostMapping("/interaction-tags")
    @Operation(summary = "创建互动标签")
    public Result<InteractionTag> createInteractionTag(@RequestBody InteractionTag tag, HttpServletRequest request) {
        requireAdmin(request);
        interactionTagService.save(tag);
        return Result.success(tag);
    }

    @PatchMapping("/interaction-tags/{id}")
    @Operation(summary = "更新互动标签")
    public Result<InteractionTag> updateInteractionTag(@PathVariable String id,
                                                       @RequestBody InteractionTag tag,
                                                       HttpServletRequest request) {
        requireAdmin(request);
        InteractionTag existing = interactionTagService.getById(id);
        if (existing == null) {
            return Result.fail("标签不存在");
        }
        if (tag.getName() != null) existing.setName(tag.getName());
        if (tag.getSortOrder() != null) existing.setSortOrder(tag.getSortOrder());
        if (tag.getEnabled() != null) existing.setEnabled(tag.getEnabled());
        interactionTagService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/interaction-tags/{id}")
    @Operation(summary = "删除互动标签")
    public Result<Void> deleteInteractionTag(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        interactionTagService.removeById(id);
        return Result.success();
    }

    @GetMapping("/account-categories")
    @Operation(summary = "获取账号分类管理列表")
    public Result<List<AccountCategory>> listAccountCategories(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(accountCategoryService.list());
    }

    @PostMapping("/account-categories")
    @Operation(summary = "创建账号分类")
    public Result<AccountCategory> createAccountCategory(@RequestBody AccountCategory category,
                                                         HttpServletRequest request) {
        requireAdmin(request);
        accountCategoryService.save(category);
        return Result.success(category);
    }

    @PatchMapping("/account-categories/{id}")
    @Operation(summary = "更新账号分类")
    public Result<AccountCategory> updateAccountCategory(@PathVariable String id,
                                                         @RequestBody AccountCategory category,
                                                         HttpServletRequest request) {
        requireAdmin(request);
        AccountCategory existing = accountCategoryService.getById(id);
        if (existing == null) {
            return Result.fail("分类不存在");
        }
        if (category.getAccountType() != null) existing.setAccountType(category.getAccountType());
        if (category.getName() != null) existing.setName(category.getName());
        if (category.getSelectable() != null) existing.setSelectable(category.getSelectable());
        if (category.getDisplayLabel() != null) existing.setDisplayLabel(category.getDisplayLabel());
        if (category.getSortOrder() != null) existing.setSortOrder(category.getSortOrder());
        if (category.getEnabled() != null) existing.setEnabled(category.getEnabled());
        accountCategoryService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/account-categories/{id}")
    @Operation(summary = "删除账号分类")
    public Result<Void> deleteAccountCategory(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        accountCategoryService.removeById(id);
        return Result.success();
    }

    @GetMapping("/dragon-skill-categories")
    @Operation(summary = "获取技艺分类管理列表")
    public Result<List<DragonSkillCategory>> listDragonSkillCategories(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(dragonSkillCategoryService.list());
    }

    @PostMapping("/dragon-skill-categories")
    @Operation(summary = "创建技艺分类")
    public Result<DragonSkillCategory> createDragonSkillCategory(@RequestBody DragonSkillCategory category,
                                                                 HttpServletRequest request) {
        requireAdmin(request);
        dragonSkillCategoryService.save(category);
        return Result.success(category);
    }

    @PatchMapping("/dragon-skill-categories/{id}")
    @Operation(summary = "更新技艺分类")
    public Result<DragonSkillCategory> updateDragonSkillCategory(@PathVariable String id,
                                                                 @RequestBody DragonSkillCategory category,
                                                                 HttpServletRequest request) {
        requireAdmin(request);
        DragonSkillCategory existing = dragonSkillCategoryService.getById(id);
        if (existing == null) {
            return Result.fail("分类不存在");
        }
        if (category.getName() != null) existing.setName(category.getName());
        if (category.getSubtitle() != null) existing.setSubtitle(category.getSubtitle());
        if (category.getIcon() != null) existing.setIcon(category.getIcon());
        if (category.getShowOnHome() != null) existing.setShowOnHome(category.getShowOnHome());
        if (category.getSelectable() != null) existing.setSelectable(category.getSelectable());
        if (category.getTargetType() != null) existing.setTargetType(category.getTargetType());
        if (category.getTargetValue() != null) existing.setTargetValue(category.getTargetValue());
        if (category.getSortOrder() != null) existing.setSortOrder(category.getSortOrder());
        if (category.getEnabled() != null) existing.setEnabled(category.getEnabled());
        dragonSkillCategoryService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/dragon-skill-categories/{id}")
    @Operation(summary = "删除技艺分类")
    public Result<Void> deleteDragonSkillCategory(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        dragonSkillCategoryService.removeById(id);
        return Result.success();
    }

    @GetMapping("/subtitles")
    @Operation(summary = "获取副标题管理列表")
    public Result<List<DictSubtitle>> listSubtitles(HttpServletRequest request) {
        requireAdmin(request);
        return Result.success(dictSubtitleService.list());
    }

    @PostMapping("/subtitles")
    @Operation(summary = "创建副标题")
    public Result<DictSubtitle> createSubtitle(@RequestBody DictSubtitle subtitle, HttpServletRequest request) {
        requireAdmin(request);
        dictSubtitleService.save(subtitle);
        return Result.success(subtitle);
    }

    @DeleteMapping("/subtitles/{id}")
    @Operation(summary = "删除副标题")
    public Result<Void> deleteSubtitle(@PathVariable Integer id, HttpServletRequest request) {
        requireAdmin(request);
        dictSubtitleService.removeById(id);
        return Result.success();
    }

    @GetMapping({"/ads", "/banners"})
    @Operation(summary = "获取轮播图管理列表")
    public Result<?> listAds(@RequestParam(required = false) Integer page,
                             @RequestParam(required = false) Integer size,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String bannerType,
                             HttpServletRequest request) {
        requireAdmin(request);
        if (page != null) {
            return Result.success(adService.pageQuery(page, size, keyword, bannerType));
        }
        return Result.success(adService.list());
    }

    @PostMapping({"/ads", "/banners"})
    @Operation(summary = "创建轮播图")
    public Result<Ad> createAd(@RequestBody Ad ad, HttpServletRequest request) {
        requireAdmin(request);
        if (ad.getId() == null || ad.getId().isEmpty()) {
            ad.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
        }
        adService.save(ad);
        return Result.success(ad);
    }

    @PatchMapping({"/ads/{id}", "/banners/{id}"})
    @Operation(summary = "更新轮播图")
    public Result<Ad> updateAd(@PathVariable String id, @RequestBody Ad ad, HttpServletRequest request) {
        requireAdmin(request);
        Ad existing = adService.getById(id);
        if (existing == null) {
            return Result.fail("广告不存在");
        }
        if (ad.getTitle() != null) existing.setTitle(ad.getTitle());
        if (ad.getSubtitle() != null) existing.setSubtitle(ad.getSubtitle());
        if (ad.getImageUrl() != null) existing.setImageUrl(ad.getImageUrl());
        if (ad.getLinkUrl() != null) existing.setLinkUrl(ad.getLinkUrl());
        if (ad.getPositions() != null) existing.setPositions(ad.getPositions());
        if (ad.getBannerType() != null) existing.setBannerType(ad.getBannerType());
        if (ad.getTargetType() != null) existing.setTargetType(ad.getTargetType());
        if (ad.getTargetValue() != null) existing.setTargetValue(ad.getTargetValue());
        if (ad.getEnabled() != null) existing.setEnabled(ad.getEnabled());
        adService.updateById(existing);
        return Result.success(existing);
    }

    @PatchMapping({"/ads/{id}/toggle", "/banners/{id}/toggle"})
    @Operation(summary = "切换轮播图启用状态")
    public Result<Void> toggleAdStatus(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        Ad existing = adService.getById(id);
        if (existing == null) {
            return Result.fail("广告不存在");
        }
        existing.setEnabled(!existing.getEnabled());
        adService.updateById(existing);
        return Result.success();
    }

    @DeleteMapping({"/ads/{id}", "/banners/{id}"})
    @Operation(summary = "删除轮播图")
    public Result<Void> deleteAd(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        adService.removeById(id);
        return Result.success();
    }

    @GetMapping("/posts/{id}/review-logs")
    @Operation(summary = "获取帖子审核记录")
    public Result<List<PostReviewLog>> listPostReviewLogs(@PathVariable String id, HttpServletRequest request) {
        SysUser currentUser = requireCurrentUser(request);
        ensureOwnPostOrAdmin(currentUser, id);
        return Result.success(postReviewLogService.listByPostId(id));
    }

    @GetMapping("/posts/{id}/media")
    @Operation(summary = "获取帖子媒体列表")
    public Result<List<PostMedia>> listPostMedia(@PathVariable String id, HttpServletRequest request) {
        SysUser currentUser = requireCurrentUser(request);
        ensureOwnPostOrAdmin(currentUser, id);
        return Result.success(postMediaService.listByPostId(id));
    }

    @GetMapping("/sys-users")
    @Operation(summary = "获取系统用户列表")
    public Result<?> listSysUsers(@RequestParam(required = false) Integer page,
                                  @RequestParam(required = false) Integer size,
                                  @RequestParam(required = false) String role,
                                  @RequestParam(required = false) String keyword,
                                  HttpServletRequest request) {
        requireAdmin(request);
        if (page != null) {
            return Result.success(sysUserService.pageQuery(page, size, role, keyword));
        }
        return Result.success(sysUserService.list());
    }

    @GetMapping("/app-versions")
    @Operation(summary = "获取 App 版本列表")
    public Result<?> listAppVersions(@RequestParam(required = false) Integer page,
                                     @RequestParam(required = false) Integer size,
                                     @RequestParam(required = false) String platform,
                                     HttpServletRequest request) {
        requireAdmin(request);
        if (page != null) {
            return Result.success(appVersionReleaseService.pageQuery(page, size, platform));
        }
        return Result.success(appVersionReleaseService.lambdaQuery()
                .orderByDesc(AppVersionRelease::getPublished)
                .orderByDesc(AppVersionRelease::getReleaseTime)
                .list());
    }

    @PostMapping("/app-versions")
    @Operation(summary = "创建 App 版本")
    public Result<AppVersionRelease> createAppVersion(@RequestBody AppVersionRelease release, HttpServletRequest request) {
        requireAdmin(request);
        if (release.getId() == null || release.getId().isEmpty()) {
            release.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
        }
        normalizeAppVersionRelease(release);
        validateAppVersionRelease(release);
        applyReleaseTimePolicy(release, null);
        appVersionReleaseService.save(release);
        return Result.success(release);
    }

    @PatchMapping("/app-versions/{id}")
    @Operation(summary = "更新 App 版本")
    public Result<AppVersionRelease> updateAppVersion(@PathVariable String id,
                                                      @RequestBody AppVersionRelease release,
                                                      HttpServletRequest request) {
        requireAdmin(request);
        AppVersionRelease existing = appVersionReleaseService.getById(id);
        if (existing == null) {
            return Result.fail("版本记录不存在");
        }
        AppVersionRelease beforeUpdate = new AppVersionRelease();
        beforeUpdate.setPlatform(existing.getPlatform());
        beforeUpdate.setVersionName(existing.getVersionName());
        beforeUpdate.setPublished(existing.getPublished());
        beforeUpdate.setReleaseTime(existing.getReleaseTime());
        if (release.getPlatform() != null) existing.setPlatform(release.getPlatform());
        if (release.getVersionName() != null) existing.setVersionName(release.getVersionName());
        if (release.getTitle() != null) existing.setTitle(release.getTitle());
        if (release.getReleaseNotes() != null) existing.setReleaseNotes(release.getReleaseNotes());
        if (release.getDownloadUrl() != null) existing.setDownloadUrl(release.getDownloadUrl());
        if (release.getStoreUrl() != null) existing.setStoreUrl(release.getStoreUrl());
        if (release.getForceUpdate() != null) existing.setForceUpdate(release.getForceUpdate());
        if (release.getFileHash() != null) existing.setFileHash(release.getFileHash());
        if (release.getFileHashType() != null) existing.setFileHashType(release.getFileHashType());
        if (release.getPublished() != null) existing.setPublished(release.getPublished());
        if (release.getEnabled() != null) existing.setEnabled(release.getEnabled());
        if (release.getReleaseTime() != null) existing.setReleaseTime(release.getReleaseTime());
        normalizeAppVersionRelease(existing);
        validateAppVersionRelease(existing);
        applyReleaseTimePolicy(existing, beforeUpdate);
        appVersionReleaseService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/app-versions/{id}")
    @Operation(summary = "删除 App 版本")
    public Result<Void> deleteAppVersion(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        appVersionReleaseService.removeById(id);
        return Result.success();
    }

    @PostMapping("/sys-users")
    @Operation(summary = "创建系统用户")
    public Result<SysUser> createSysUser(@RequestBody SysUser sysUser, HttpServletRequest request) {
        requireAdmin(request);
        sysUser.setPasswordHash(normalizePasswordHash(sysUser.getPasswordHash()));
        sysUserService.save(sysUser);
        return Result.success(sysUser);
    }

    @PatchMapping("/sys-users/{id}")
    @Operation(summary = "更新系统用户")
    public Result<SysUser> updateSysUser(@PathVariable String id, @RequestBody SysUser sysUser, HttpServletRequest request) {
        requireAdmin(request);
        SysUser existing = sysUserService.getById(id);
        if (existing == null) {
            return Result.fail("账号不存在");
        }
        if (sysUser.getAccount() != null) existing.setAccount(sysUser.getAccount());
        if (sysUser.getPasswordHash() != null) existing.setPasswordHash(normalizePasswordHash(sysUser.getPasswordHash()));
        if (sysUser.getRole() != null) existing.setRole(sysUser.getRole());
        if (sysUser.getTeamId() != null) existing.setTeamId(sysUser.getTeamId());
        if (sysUser.getStatus() != null) existing.setStatus(sysUser.getStatus());
        sysUserService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/sys-users/{id}")
    @Operation(summary = "删除系统用户")
    public Result<Void> deleteSysUser(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        sysUserService.removeById(id);
        return Result.success();
    }

    @PatchMapping("/sys-users/{id}/status")
    @Operation(summary = "切换系统用户状态")
    public Result<Void> toggleSysUserStatus(@PathVariable String id, HttpServletRequest request) {
        requireAdmin(request);
        SysUser existing = sysUserService.getById(id);
        if (existing == null) {
            return Result.fail("账号不存在");
        }
        existing.setStatus(!existing.getStatus());
        sysUserService.updateById(existing);
        return Result.success();
    }

    @PostMapping("/login")
    @Operation(summary = "后台登录")
    public Result<?> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        SysUser user = sysUserService.lambdaQuery()
                .eq(SysUser::getAccount, request.getAccount())
                .one();
        if (user == null) {
            return Result.fail("账号不存在");
        }
        if (!user.getStatus()) {
            return Result.fail("账号已禁用");
        }
        if (!passwordMatches(request.getPassword(), user.getPasswordHash())) {
            return Result.fail("密码错误");
        }
        
        // 记录登录日志
        String ipAddress = getClientIp(httpRequest);
        adminLogService.log(user.getId(), user.getNickname(), "LOGIN", ipAddress);
        
        return Result.success(buildLoginVO(user));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新后台登录 token")
    public Result<LoginVO> refreshToken(HttpServletRequest request) {
        SysUser user = requireCurrentUser(request);
        return Result.success(buildLoginVO(user));
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }

    @Data
    public static class LoginRequest {
        private String account;
        private String password;
    }

    @Data
    public static class LoginVO {
        private String id;
        private String account;
        private String nickname;
        private String role;
        private String teamId;
        private String token;
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.setId(user.getId());
        vo.setAccount(user.getAccount());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setTeamId(user.getTeamId());
        vo.setToken(jwtTokenService.generateToken(user));
        return vo;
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

    private String normalizePasswordHash(String password) {
        if (password == null) {
            return null;
        }
        String trimmed = password.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        if (MD5_PATTERN.matcher(trimmed).matches()) {
            return trimmed.toLowerCase();
        }
        return org.springframework.util.DigestUtils.md5DigestAsHex(trimmed.getBytes(StandardCharsets.UTF_8));
    }

    private void normalizeAppVersionRelease(AppVersionRelease release) {
        if (release.getPlatform() != null) {
            release.setPlatform(release.getPlatform().trim().toLowerCase());
        }
        if (release.getVersionName() != null) {
            release.setVersionName(release.getVersionName().trim());
        }
        if (release.getTitle() != null) {
            release.setTitle(release.getTitle().trim());
        }
        if (release.getDownloadUrl() != null) {
            release.setDownloadUrl(release.getDownloadUrl().trim());
        }
        if (release.getStoreUrl() != null) {
            release.setStoreUrl(release.getStoreUrl().trim());
        }
        if (release.getFileHash() != null) {
            release.setFileHash(release.getFileHash().trim().toLowerCase());
        }
        if (release.getFileHashType() != null) {
            release.setFileHashType(release.getFileHashType().trim().toLowerCase());
        }
        if (release.getPublished() == null) {
            release.setPublished(Boolean.FALSE);
        }
        if (release.getEnabled() == null) {
            release.setEnabled(Boolean.TRUE);
        }
        if (release.getForceUpdate() == null) {
            release.setForceUpdate(Boolean.FALSE);
        }
        if (release.getFileHash() != null && !release.getFileHash().isEmpty()) {
            if (release.getFileHashType() == null || release.getFileHashType().isEmpty()) {
                release.setFileHashType("sha256");
            }
        }
    }

    private void validateAppVersionRelease(AppVersionRelease release) {
        String platform = release.getPlatform();
        if (!"android".equals(platform) && !"ios".equals(platform)) {
            throw new BusinessException(ResultCodeEnum.FAIL, "平台仅支持 android 或 ios");
        }
        if (release.getVersionName() == null || release.getVersionName().isEmpty()) {
            throw new BusinessException(ResultCodeEnum.FAIL, "版本名称不能为空");
        }
        boolean hasDownloadUrl = release.getDownloadUrl() != null && !release.getDownloadUrl().isEmpty();
        boolean hasStoreUrl = release.getStoreUrl() != null && !release.getStoreUrl().isEmpty();
        if ("android".equals(platform) && !hasDownloadUrl && !hasStoreUrl) {
            throw new BusinessException(ResultCodeEnum.FAIL, "Android 请提供下载地址或应用商店地址");
        }
        if ("ios".equals(platform) && !hasStoreUrl) {
            throw new BusinessException(ResultCodeEnum.FAIL, "iOS 请提供应用商店地址");
        }
        if (release.getFileHashType() != null && !release.getFileHashType().isEmpty()
                && !"sha256".equals(release.getFileHashType())) {
            throw new BusinessException(ResultCodeEnum.FAIL, "当前仅支持 sha256 文件校验");
        }
    }

    private void applyReleaseTimePolicy(AppVersionRelease release, AppVersionRelease previous) {
        if (Boolean.TRUE.equals(release.getPublished())) {
            boolean wasPublished = previous != null && Boolean.TRUE.equals(previous.getPublished());
            if (!wasPublished && release.getReleaseTime() == null) {
                release.setReleaseTime(LocalDateTime.now());
            }
            return;
        }
        if (release.getReleaseTime() == null) {
            return;
        }
        boolean keepExisting = previous != null
                && previous.getReleaseTime() != null
                && previous.getReleaseTime().equals(release.getReleaseTime());
        if (!keepExisting) {
            release.setReleaseTime(null);
        }
    }

    private boolean passwordMatches(String rawPassword, String storedPasswordHash) {
        if (rawPassword == null || storedPasswordHash == null) {
            return false;
        }
        String normalizedStored = storedPasswordHash.trim();
        String normalizedRaw = rawPassword.trim();
        String rawMd5 = org.springframework.util.DigestUtils.md5DigestAsHex(normalizedRaw.getBytes(StandardCharsets.UTF_8));
        return normalizedStored.equalsIgnoreCase(rawMd5) || normalizedStored.equals(normalizedRaw);
    }

    private SysUser requireCurrentUser(HttpServletRequest request) {
        Object userAttr = request.getAttribute(AdminAccessInterceptor.CURRENT_ADMIN_USER_ATTR);
        if (userAttr instanceof SysUser) {
            return (SysUser) userAttr;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "未登录或登录已失效");
        }
        String token = authorization.substring(7).trim();
        if (token.isEmpty()) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "未登录或登录已失效");
        }
        String userId;
        try {
            userId = jwtTokenService.parseToken(token).getBody().getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "登录凭证无效");
        }
        SysUser user = sysUserService.getById(userId.trim());
        if (user == null || !Boolean.TRUE.equals(user.getStatus())) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "当前登录用户无效");
        }
        return user;
    }

    private SysUser requireAdmin(HttpServletRequest request) {
        SysUser user = requireCurrentUser(request);
        if (!isAdmin(user)) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "无权限操作");
        }
        return user;
    }

    private boolean isAdmin(SysUser user) {
        return user != null && "admin".equals(user.getRole());
    }

    private void ensureOwnTeamOrAdmin(SysUser user, String teamId) {
        if (isAdmin(user)) {
            return;
        }
        if (teamId == null || !teamId.equals(user.getTeamId())) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "无权限操作该队伍信息");
        }
    }

    private void ensureOwnPostOrAdmin(SysUser user, String postId) {
        if (isAdmin(user)) {
            return;
        }
        Post post = postService.getById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        if (!post.getAccountId().equals(user.getTeamId())) {
            throw new BusinessException(ResultCodeEnum.FORBIDDEN, "无权限查看该帖子数据");
        }
    }

    private com.baomidou.mybatisplus.core.metadata.IPage<Account> buildOwnAccountPage(SysUser currentUser, AccountQueryDTO dto) {
        PageWrapper pageWrapper = resolvePage(dto);
        Account account = currentUser.getTeamId() != null ? accountService.getById(currentUser.getTeamId()) : null;
        List<Account> records = matchesOwnAccount(dto, account) ? Collections.singletonList(account) : Collections.emptyList();
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Account> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageWrapper.page, pageWrapper.size);
        page.setRecords(records);
        page.setTotal(records.size());
        return page;
    }

    private boolean matchesOwnAccount(AccountQueryDTO dto, Account account) {
        if (account == null) {
            return false;
        }
        if (dto.getAccountType() != null && !dto.getAccountType().trim().isEmpty()) {
            String normalizedType = normalizeAccountType(dto.getAccountType().trim());
            if (!normalizedType.equals(account.getAccountType())) {
                return false;
            }
        }
        if (dto.getCategory() != null && !dto.getCategory().trim().isEmpty()) {
            if (account.getCategory() == null || !account.getCategory().contains(dto.getCategory().trim())) {
                return false;
            }
        }
        if (dto.getKeyword() != null && !dto.getKeyword().trim().isEmpty()) {
            String keyword = dto.getKeyword().trim();
            return containsText(account.getName(), keyword)
                    || containsText(account.getCategory(), keyword)
                    || containsText(account.getSlogan(), keyword);
        }
        return true;
    }

    private boolean containsText(String value, String keyword) {
        return value != null && value.contains(keyword);
    }

    private PageWrapper resolvePage(AccountQueryDTO dto) {
        long page = dto.getPage() != null ? dto.getPage() : 1L;
        long size = dto.getSize() != null ? dto.getSize() : 10L;
        return new PageWrapper(page, size);
    }

    private static class PageWrapper {
        private final long page;
        private final long size;

        private PageWrapper(long page, long size) {
            this.page = page;
            this.size = size;
        }
    }
}
