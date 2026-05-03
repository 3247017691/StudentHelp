package com.example.studyhelper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.studyhelper.common.BusinessException;
import com.example.studyhelper.common.ResultCode;
import com.example.studyhelper.dto.ai.AiAnalysisRequestDTO;
import com.example.studyhelper.entity.StudyPlan;
import com.example.studyhelper.entity.WrongQuestion;
import com.example.studyhelper.entity.User;
import com.example.studyhelper.mapper.StudyPlanMapper;
import com.example.studyhelper.mapper.UserMapper;
import com.example.studyhelper.mapper.WrongQuestionMapper;
import com.example.studyhelper.service.AiAnalysisService;
import com.example.studyhelper.service.RecommendService;
import com.example.studyhelper.service.StatService;
import com.example.studyhelper.vo.ai.AiAnalysisVO;
import com.example.studyhelper.vo.recommend.RecommendItemVO;
import com.example.studyhelper.vo.stat.DailyStatVO;
import com.example.studyhelper.vo.stat.SubjectStatVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Service
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisServiceImpl.class);

    private static final Pattern PRIVATE_IP = Pattern.compile(
            "^(0\\.0\\.0\\.0|127\\.|10\\.|172\\.(1[6-9]|2[0-9]|3[0-1])\\.|192\\.168\\.|169\\.254\\.).*");
    private static final Predicate<String> IS_PRIVATE_HOST = host ->
            host.equals("localhost") || host.equals("0.0.0.0") || host.equals("[::1]") || PRIVATE_IP.matcher(host).matches();

    private final UserMapper userMapper;
    private final StudyPlanMapper studyPlanMapper;
    private final WrongQuestionMapper wrongQuestionMapper;
    private final RecommendService recommendService;
    private final StatService statService;

    @Value("${app.ai.allowed-hosts:api.openai.com,api.deepseek.com,api.moonshot.cn,api.siliconflow.cn,dashscope.aliyuncs.com}")
    private String allowedHostsConfig;

    public AiAnalysisServiceImpl(
            UserMapper userMapper, StudyPlanMapper studyPlanMapper,
            WrongQuestionMapper wrongQuestionMapper,
            RecommendService recommendService, StatService statService) {
        this.userMapper = userMapper;
        this.studyPlanMapper = studyPlanMapper;
        this.wrongQuestionMapper = wrongQuestionMapper;
        this.recommendService = recommendService;
        this.statService = statService;
    }

    @Override
    public AiAnalysisVO analyze(Long userId, AiAnalysisRequestDTO dto) {
        validateBaseUrl(dto.getBaseUrl());

        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");

        Map<String, Object> payload = buildPayload(user, userId, dto);
        WebClient client = buildWebClient(dto);

        Map<String, Object> response;
        try {
            response = client.post()
                    .uri(resolveRequestPath(dto.getBaseUrl()))
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block(Duration.ofSeconds(90));
        } catch (Exception ex) {
            log.error("AI接口调用失败: userId={}, model={}", userId, dto.getModel(), ex);
            throw new BusinessException(ResultCode.BAD_REQUEST, "AI接口调用失败，请检查接口地址和API Key是否正确");
        }

        return new AiAnalysisVO(dto.getModel(), extractContent(response));
    }

    private void validateBaseUrl(String baseUrl) {
        try {
            URI uri = URI.create(baseUrl.trim());
            String scheme = uri.getScheme();
            if (scheme == null || !List.of("http", "https").contains(scheme.toLowerCase())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "AI接口地址必须使用 http 或 https 协议");
            }
            String host = uri.getHost();
            if (host == null) throw new BusinessException(ResultCode.BAD_REQUEST, "AI接口地址格式不正确");

            if (IS_PRIVATE_HOST.test(host)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "AI接口地址不允许访问内网地址");
            }

            try {
                InetAddress addr = InetAddress.getByName(host);
                if (addr.isLoopbackAddress() || addr.isSiteLocalAddress() || addr.isLinkLocalAddress()) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "AI接口地址不允许访问内网地址");
                }
            } catch (UnknownHostException ignored) {}

            Set<String> allowedHosts = Arrays.stream(allowedHostsConfig.split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
            if (!allowedHosts.isEmpty() && !allowedHosts.contains(host)) {
                throw new BusinessException(ResultCode.BAD_REQUEST,
                        "AI接口地址不在允许列表中，当前支持: " + String.join(", ", allowedHosts));
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "AI接口地址格式不正确");
        }
    }

    private WebClient buildWebClient(AiAnalysisRequestDTO dto) {
        return WebClient.builder()
                .baseUrl(resolveRequestBase(dto.getBaseUrl()))
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + dto.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    private Map<String, Object> buildPayload(User user, Long userId, AiAnalysisRequestDTO dto) {
        List<StudyPlan> plans = studyPlanMapper.selectList(
                new LambdaQueryWrapper<StudyPlan>().eq(StudyPlan::getUserId, userId)
                        .orderByDesc(StudyPlan::getPlanDate).last("LIMIT 10"));
        List<WrongQuestion> wrongs = wrongQuestionMapper.selectList(
                new LambdaQueryWrapper<WrongQuestion>().eq(WrongQuestion::getUserId, userId)
                        .orderByDesc(WrongQuestion::getCreateTime).last("LIMIT 10"));
        List<RecommendItemVO> recommendations = recommendService.getRecommendations(userId, null);
        DailyStatVO dailyStat = statService.getDailyStat(userId);
        List<SubjectStatVO> subjectStats = statService.getSubjectStat(userId);

        String prompt = buildPrompt(user, plans, wrongs, recommendations, dailyStat, subjectStats, dto.getExtraPrompt());

        Map<String, Object> body = new HashMap<>();
        body.put("model", dto.getModel());
        body.put("messages", List.of(
                Map.of("role", "system", "content", getSystemPrompt()),
                Map.of("role", "user", "content", prompt)
        ));
        body.put("temperature", 0.35);
        return body;
    }

    private String getSystemPrompt() {
        return String.join("\n",
                "你是一名严格但耐心的学习教练，而不是泛泛而谈的聊天助手。",
                "你必须只基于提供的学习数据分析，不要臆造用户没有出现过的学科、考试或习惯。",
                "输出必须具体，优先指出最关键的 2-3 个问题，再给出能立刻执行的建议。",
                "建议必须和计划、错题标签、学习时长趋势、推荐资料直接对应。",
                "如果数据不足，要明确指出哪里不足，而不是编造结论。");
    }

    private String buildPrompt(
            User user, List<StudyPlan> plans, List<WrongQuestion> wrongs,
            List<RecommendItemVO> recommendations, DailyStatVO dailyStat,
            List<SubjectStatVO> subjectStats, String extraPrompt) {

        int completedCount = countByStatus(plans, 2);
        int inProgressCount = countByStatus(plans, 1);
        int pendingCount = countByStatus(plans, 0);
        int totalTarget = sumField(plans, StudyPlan::getTargetMinutes);
        int totalDone = sumField(plans, StudyPlan::getCompletedMinutes);
        int sevenDayTotal = dailyStat.getDurations().stream().mapToInt(Integer::intValue).sum();
        double avgDaily = dailyStat.getDurations().isEmpty() ? 0 : 1.0 * sevenDayTotal / dailyStat.getDurations().size();
        List<String> topWrongTags = extractTopTags(wrongs, 5);

        StringBuilder sb = new StringBuilder();
        sb.append("请基于下面的学习数据，输出一份高质量的中文学习分析。\n\n");
        sb.append("输出格式必须固定为以下 5 个部分，并且每部分都要有具体内容:\n");
        sb.append("一、学习状态总览\n二、最值得优先解决的问题\n三、数据支撑下的原因分析\n");
        sb.append("四、接下来 3 到 5 条具体行动建议\n五、推荐资料该怎么用\n\n");
        sb.append("写作要求:\n");
        sb.append("1. 不要空话，不要只说'继续加油'、'保持努力'这类泛泛建议\n");
        sb.append("2. 必须引用下面的数据，比如哪门学科错题多、哪几天学习时长低、哪些计划完成差\n");
        sb.append("3. 如果发现用户偏科、拖延、计划和执行不匹配，要直接指出\n");
        sb.append("4. 建议必须有动作，例如'每天晚上 20:00 先做 2 道二次函数错题再开始新题'\n");
        sb.append("5. 如果数据不足，要明确说明'当前数据不足以判断某项结论'\n\n");

        sb.append("用户信息:\n- 用户名: ").append(user.getUsername())
                .append("\n- 昵称: ").append(user.getNickname()).append("\n\n");

        sb.append("关键摘要数据:\n- 计划总数: ").append(plans.size())
                .append("\n- 已完成计划数: ").append(completedCount)
                .append("\n- 进行中计划数: ").append(inProgressCount)
                .append("\n- 未开始计划数: ").append(pendingCount)
                .append("\n- 计划目标总分钟: ").append(totalTarget)
                .append("\n- 已完成总分钟: ").append(totalDone)
                .append("\n- 最近7天学习总分钟: ").append(sevenDayTotal)
                .append("\n- 最近7天日均学习分钟: ").append(String.format(Locale.ROOT, "%.1f", avgDaily))
                .append("\n- 高频错题标签: ").append(topWrongTags.isEmpty() ? "暂无" : String.join(", ", topWrongTags))
                .append("\n\n");

        sb.append("学习计划:\n");
        plans.stream().map(p -> "- " + p.getTitle() + " | 科目:" + p.getSubject()
                + " | 进度:" + p.getCompletedMinutes() + "/" + p.getTargetMinutes()
                + " | 状态:" + planStatusText(p.getStatus())
                + " | 日期:" + p.getPlanDate() + "\n").forEach(sb::append);

        sb.append("\n错题情况:\n");
        wrongs.stream().map(w -> "- 科目:" + w.getSubject()
                + " | 标签:" + Optional.ofNullable(w.getTags()).orElse("无")
                + " | 错因:" + truncate(w.getErrorReason(), 50)
                + " | 题目:" + truncate(w.getQuestionText(), 80) + "\n").forEach(sb::append);

        sb.append("\n最近7天学习时长:\n- ");
        sb.append(IntStream.range(0, dailyStat.getDates().size())
                .mapToObj(i -> dailyStat.getDates().get(i) + ":" + dailyStat.getDurations().get(i))
                .collect(Collectors.joining(", "))).append("\n");

        sb.append("\n错题科目分布:\n- ");
        sb.append(subjectStats.stream().map(s -> s.getName() + ":" + s.getValue())
                .collect(Collectors.joining(", "))).append("\n");

        sb.append("\n系统推荐资料:\n");
        recommendations.stream().map(r -> "- " + r.getTitle() + " | 科目:" + r.getSubject()
                + " | 标签:" + r.getTags() + " | 难度:" + r.getDifficulty() + "\n").forEach(sb::append);

        Optional.ofNullable(extraPrompt)
                .filter(s -> !s.trim().isEmpty())
                .ifPresent(p -> sb.append("\n用户补充要求:\n").append(p.trim()).append("\n"));

        return sb.toString();
    }

    private int countByStatus(List<StudyPlan> plans, int status) {
        return (int) plans.stream().filter(p -> Objects.equals(p.getStatus(), status)).count();
    }

    private int sumField(List<StudyPlan> plans, java.util.function.ToIntFunction<StudyPlan> mapper) {
        return plans.stream().mapToInt(mapper).sum();
    }

    private List<String> extractTopTags(List<WrongQuestion> wrongs, int limit) {
        return wrongs.stream()
                .flatMap(w -> Optional.ofNullable(w.getTags())
                        .map(t -> Arrays.stream(t.split(",")).map(String::trim).filter(s -> !s.isEmpty()))
                        .orElse(Stream.empty()))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private String planStatusText(Integer status) {
        return Objects.equals(status, 2) ? "已完成" : Objects.equals(status, 1) ? "进行中" : "未开始";
    }

    private String extractContent(Map<String, Object> response) {
        return Optional.ofNullable(response)
                .map(r -> ((List<?>) r.get("choices")))
                .filter(l -> !l.isEmpty())
                .map(l -> ((Map<?, ?>) l.get(0)).get("message"))
                .filter(Map.class::isInstance)
                .map(m -> String.valueOf(((Map<?, ?>) m).get("content")))
                .orElse("");
    }

    private String resolveRequestBase(String baseUrl) {
        String normalized = baseUrl.trim().replaceAll("/+$", "");
        return normalized.endsWith("/chat/completions")
                ? normalized.substring(0, normalized.length() - "/chat/completions".length())
                : normalized;
    }

    private String resolveRequestPath(String baseUrl) {
        String normalized = baseUrl.trim().replaceAll("/+$", "");
        if (normalized.endsWith("/chat/completions")) return "/chat/completions";
        return normalized.endsWith("/v1") ? "/chat/completions" : "/v1/chat/completions";
    }

    private String truncate(String text, int maxLength) {
        return Optional.ofNullable(text)
                .map(t -> t.length() <= maxLength ? t : t.substring(0, maxLength) + "...")
                .orElse("");
    }
}