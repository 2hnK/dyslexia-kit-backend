package com.dyslexia.dyslexia.service;

import com.dyslexia.dyslexia.entity.Document;
import com.dyslexia.dyslexia.entity.Guardian;
import com.dyslexia.dyslexia.entity.Page;
import com.dyslexia.dyslexia.entity.PageTip;
import com.dyslexia.dyslexia.entity.Student;
import com.dyslexia.dyslexia.entity.StudentTextbookAssignment;
import com.dyslexia.dyslexia.entity.Textbook;
import com.dyslexia.dyslexia.enums.CompletionStatus;
import com.dyslexia.dyslexia.enums.ConvertProcessStatus;
import com.dyslexia.dyslexia.enums.DocumentProcessingStatus;
import com.dyslexia.dyslexia.enums.TermType;
import com.dyslexia.dyslexia.repository.DocumentRepository;
import com.dyslexia.dyslexia.repository.PageRepository;
import com.dyslexia.dyslexia.repository.StudentTextbookAssignmentRepository;
import com.dyslexia.dyslexia.repository.TextbookRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DemoDataService {

    private static final String DEMO_JOB_ID = "demo-seed-textbook";
    private static final String DEMO_TITLE = "동네 공원에서 만나는 생태계";

    private final DocumentRepository documentRepository;
    private final TextbookRepository textbookRepository;
    private final PageRepository pageRepository;
    private final StudentTextbookAssignmentRepository assignmentRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void ensureDemoData(Guardian guardian, Student student) {
        Document document = documentRepository.findByJobId(DEMO_JOB_ID)
            .orElseGet(() -> documentRepository.save(Document.builder()
                .guardian(guardian)
                .title(DEMO_TITLE)
                .originalFilename("demo-ecosystem.pdf")
                .fileSize(245_760L)
                .mimeType("application/pdf")
                .jobId(DEMO_JOB_ID)
                .build()));

        document.setProgress(100);
        document.setProcessingStatus(DocumentProcessingStatus.COMPLETED);
        documentRepository.save(document);

        Textbook textbook = textbookRepository.findByDocumentJobId(DEMO_JOB_ID)
            .orElseGet(() -> textbookRepository.save(Textbook.builder()
                .document(document)
                .guardian(guardian)
                .title(DEMO_TITLE)
                .pageCount(3)
                .learnRate(35)
                .build()));

        textbook.setConvertProcessStatus(ConvertProcessStatus.COMPLETED);
        textbook.setPageCount(3);
        textbook.setLearnRate(35);
        textbookRepository.save(textbook);

        if (pageRepository.findByTextbookIdOrderByPageNumberAsc(textbook.getId()).isEmpty()) {
            pageRepository.saveAll(buildDemoPages(textbook));
        }

        assignmentRepository.findByStudentIdAndTextbookId(student.getId(), textbook.getId())
            .orElseGet(() -> assignmentRepository.save(StudentTextbookAssignment.builder()
                .student(student)
                .textbook(textbook)
                .assignedBy(guardian)
                .currentPageNumber(1)
                .completionStatus(CompletionStatus.IN_PROGRESS)
                .totalLearningTime(540)
                .notes("데모 시연용으로 자동 배정된 교안입니다.")
                .build()));
    }

    private List<Page> buildDemoPages(Textbook textbook) {
        return List.of(
            page(textbook, 1, "공원 생태계 알아보기", 3,
                "공원에는 나무, 풀, 곤충, 새처럼 서로 영향을 주고받는 생물이 함께 살고 있습니다.",
                blocks(
                    heading("p1-h1", "공원에는 누가 살까요?"),
                    text("p1-t1", "우리가 산책하는 공원에는 여러 생물이 함께 살아갑니다. 나무는 그늘과 열매를 만들고, 곤충은 꽃가루를 옮기며, 새는 작은 벌레를 먹습니다."),
                    tip("p1-tip1"),
                    list("p1-l1", "나무와 풀: 공기를 맑게 하고 숨을 곳을 만들어요.", "곤충: 꽃가루를 옮기고 다른 동물의 먹이가 돼요.", "새: 씨앗을 퍼뜨리고 벌레 수를 조절해요.")
                ),
                tipEntity("생태계", "생물이 서로 영향을 주고받으며 살아가는 공간입니다.", TermType.COMPLEX_CONCEPT)
            ),
            page(textbook, 2, "먹이 관계 이해하기", 4,
                "생물은 먹고 먹히는 관계로 연결되어 있으며, 이 연결을 먹이 사슬이라고 부릅니다.",
                blocks(
                    heading("p2-h1", "먹이 사슬은 연결 고리예요"),
                    text("p2-t1", "풀은 햇빛을 받아 자랍니다. 메뚜기는 풀을 먹고, 개구리는 메뚜기를 먹습니다. 뱀은 개구리를 먹을 수 있습니다."),
                    tip("p2-tip1"),
                    table("p2-table1")
                ),
                tipEntity("먹이 사슬", "생물이 무엇을 먹고 누구에게 먹히는지 이어 놓은 관계입니다.", TermType.DIFFICULT_WORD)
            ),
            page(textbook, 3, "우리가 할 수 있는 일", 2,
                "공원을 깨끗하게 지키면 작은 생물들이 안전하게 살아갈 수 있습니다.",
                blocks(
                    heading("p3-h1", "작은 행동이 생물을 지켜요"),
                    text("p3-t1", "쓰레기를 줍고 꽃을 함부로 꺾지 않는 행동은 공원 생태계를 지키는 데 도움이 됩니다."),
                    list("p3-l1", "쓰레기는 정해진 곳에 버리기", "곤충과 새를 괴롭히지 않기", "식물을 함부로 꺾지 않기"),
                    text("p3-t2", "오늘 산책할 때 공원에서 볼 수 있는 생물을 세 가지 찾아보세요.")
                ),
                tipEntity("보호", "소중한 것을 다치거나 사라지지 않게 지키는 일입니다.", TermType.ABSTRACT_IDEA)
            )
        );
    }

    private Page page(Textbook textbook, int pageNumber, String title, int readingLevel,
        String originalContent, JsonNode processedContent, PageTip tip) {
        Page page = Page.builder()
            .textbook(textbook)
            .pageNumber(pageNumber)
            .sectionTitle(title)
            .readingLevel(readingLevel)
            .wordCount(originalContent.length())
            .complexityScore(readingLevel / 10.0f)
            .originalContent(originalContent)
            .processedContent(processedContent)
            .processingStatus(ConvertProcessStatus.COMPLETED)
            .build();
        page.addPageTip(tip);
        return page;
    }

    private ObjectNode blocks(JsonNode... blocks) {
        ObjectNode root = objectMapper.createObjectNode();
        ArrayNode array = root.putArray("blocks");
        for (JsonNode block : blocks) {
            array.add(block);
        }
        return root;
    }

    private ObjectNode heading(String id, String text) {
        return block(id, "HEADING1").put("text", text);
    }

    private ObjectNode text(String id, String text) {
        return block(id, "TEXT").put("text", text);
    }

    private ObjectNode tip(String id) {
        return block(id, "PAGE_TIP").put("tipId", id);
    }

    private ObjectNode list(String id, String... items) {
        ObjectNode node = block(id, "LIST");
        ArrayNode array = node.putArray("items");
        for (String item : items) {
            array.add(item);
        }
        return node;
    }

    private ObjectNode table(String id) {
        ObjectNode node = block(id, "TABLE");
        node.putArray("headers").add("생물").add("먹이");
        ArrayNode rows = node.putArray("rows");
        rows.addArray().add("메뚜기").add("풀");
        rows.addArray().add("개구리").add("메뚜기");
        rows.addArray().add("뱀").add("개구리");
        return node;
    }

    private ObjectNode block(String id, String type) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("id", id);
        node.put("type", type);
        return node;
    }

    private PageTip tipEntity(String term, String explanation, TermType termType) {
        ObjectNode position = objectMapper.createObjectNode();
        position.put("start", 0);
        position.put("end", term.length());
        return PageTip.builder()
            .term(term)
            .simplifiedExplanation(explanation)
            .termPosition(position)
            .termType(termType)
            .visualAidNeeded(false)
            .readAloudText(term + "은 " + explanation)
            .build();
    }
}
