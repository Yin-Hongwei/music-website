package com.yin.music.service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import com.yin.music.model.request.AiChatRequest;
import com.yin.music.model.request.AiGenerateRequest;
import com.yin.music.model.response.AiConversationDetailResponse;
import com.yin.music.model.response.AiConversationSummaryResponse;
import com.yin.music.model.response.AiHistoryResponse;
import com.yin.music.model.response.AiReviewItemResponse;
import com.yin.music.model.response.AiSquareItemResponse;
import com.yin.music.model.response.AiTaskStatusResponse;

public interface AiMusicService {

    /** 将对话服务的流式回复逐段写入 out。 */
    void streamChat(AiChatRequest request, OutputStream out) throws IOException;

    /** 提交音乐生成任务，返回本服务侧任务 id；userId 非空时记录生成历史。 */
    String createTask(AiGenerateRequest request, Integer userId);

    /** 查询任务；任务不存在返回 null。 */
    AiTaskStatusResponse getTask(String taskId);

    /** 停止生成：标记取消并同步历史；任务不存在、已结束或不属于该用户时返回 false。 */
    boolean cancelTask(String taskId, Integer userId);

    /** 当前用户最近的生成历史（最多 50 条，新到旧）。 */
    List<AiHistoryResponse> listHistory(Integer userId);

    /** 删除历史记录及其音频文件；记录不存在或不属于该用户时返回 false。 */
    boolean deleteHistory(Integer id, Integer userId);

    /** 提交到广场审核；仅本人已生成成功的作品可提交，重复提交不报错。 */
    void publishTask(String taskId, Integer userId);

    /** 广场：仅展示审核通过的作品，按审核时间新到旧，最多 60 条。 */
    List<AiSquareItemResponse> listSquare();

    /** 管理端审核列表；status 为空或 all 时返回所有提交过的记录。 */
    List<AiReviewItemResponse> listReviews(String status);

    /** 审核：仅待审核记录可操作；驳回理由记录在 reviewNote。 */
    boolean review(Integer id, boolean approved, String note);

    /** 下架：仅已通过审核的记录可操作，下架后不再出现在音乐广场。 */
    boolean takeOffline(Integer id);

    /** 当前用户的会话列表（含一次性的旧快照迁移），按更新时间倒序，最多 100 条。 */
    List<AiConversationSummaryResponse> listConversations(Integer userId);

    /** 会话详情；不存在或不属于该用户时抛 IllegalArgumentException。 */
    AiConversationDetailResponse getConversation(Integer id, Integer userId);

    /** 创建会话并返回 id；payload 为空或过长时抛 IllegalArgumentException。 */
    Integer createConversation(String payload, Integer userId);

    /** 保存 payload / 重命名；payload 或 title 可只传其一。 */
    void saveConversation(Integer id, String payload, String title, Integer userId);

    /** 删除会话；不存在或不属于该用户时返回 false。 */
    boolean deleteConversation(Integer id, Integer userId);
}
