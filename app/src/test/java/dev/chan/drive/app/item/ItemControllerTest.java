package dev.chan.drive.app.item;

import dev.chan.drive.app.item.controller.*;
import dev.chan.drive.app.item.service.*;
import dev.chan.drive.app.item.domain.*;
import dev.chan.drive.app.item.repository.*;


import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.chan.drive.app.storage.PresignedUpload;
import dev.chan.drive.security.WithMockLoginUser;
import java.net.URI;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(value = ItemController.class)
@AutoConfigureMockMvc(addFilters = false)
class ItemControllerTest {

  @Autowired MockMvc mockMvc;
  @MockitoBean CreateItemService createItemService;
  @MockitoBean ReadItemService readItemService;
  @MockitoBean RestoreItemService restoreItemService;
  @MockitoBean TrashItemService trashItemService;
  private static final String VALID_BODY =
      """
      {"parentId": 10, "mimeType": "text/plain", "fileName": "test.txt", "fileSize": 1024}
      """;

  @Test
  @WithMockLoginUser(id = 24L)
  public void 파일_생성_성공시_업로드_정보를_반환하고_로그인한_유저로_서비스를_호출한다() throws Exception {

    // given
    final DriveItem file = DriveItemFixture.file(42L, "file", 24L);

    final PresignedUpload upload =
        new PresignedUpload(
            URI.create("http://localhost:8080/upload").toURL(),
            Map.of("Content-Type", "text/plain"),
            Instant.parse("2026-11-24T00:00:00Z"));

    given(createItemService.create(eq(24L), any())) // userId까지 스텁 조건에 포함
        .willReturn(new CreateItemService.Output(file, upload));

    // when & then
    mockMvc
        .perform(post("/api/v1/items").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.itemId").value(1))
        .andExpect(jsonPath("$.upload.url").value("http://localhost:8080/upload"))
        .andExpect(jsonPath("$.upload.requiredHeaders['Content-Type']").value("text/plain"));
  }

  /**
   * 검증 값 - mimeType이 null 또는 ""인 경우 - fileSize가 음수인 경우 - fileName이 null 또는 ""인 경우
   *
   * @param body
   * @throws Exception
   */
  @ParameterizedTest
  @ValueSource(
      strings = {
        """
           {"parentId": 10, "mimeType": "text/plain", "fileName": "test.txt", "fileSize": -1}
        """,
        """
          {"parentId": 10, "mimeType": "text/plain", "fileName": "", "fileSize": 10}
        """,
        """
          {"parentId": 10, "mimeType": "", "fileName": "", "fileSize": 10}
        """,
        """
          {"parentId": 10, "mimeType": "text/plain", "fileName": null, "fileSize": 10}
        """,
        """
          {"parentId": null, "mimeType": null, "fileName": "text.txt", "fileSize": 10}
        """,
      })
  @WithMockLoginUser(id = 24L)
  void 요청값이_올바르지_않으면_400이고_서비스를_호출하지_않는다(final String body) throws Exception {
    mockMvc
        .perform(post("/api/v1/items").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(createItemService);
  }

  @Test
  @WithMockLoginUser(id = 24L)
  void 요청_본문이_없으면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc
        .perform(post("/api/v1/items").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(createItemService);
  }

  @Test
  @WithMockLoginUser(id = 24L)
  void 목록_조회에_부모_ID가_없으면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(get("/api/v1/items")).andExpect(status().isBadRequest());

    verifyNoInteractions(readItemService);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "0", "-1", "abc"})
  @WithMockLoginUser(id = 24L)
  void 목록_조회_부모_ID가_비어있거나_양수가_아니면_400이고_서비스를_호출하지_않는다(
      final String parentId) throws Exception {
    mockMvc
        .perform(get("/api/v1/items").param("parentId", parentId))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(readItemService);
  }

  @Test
  @WithMockLoginUser(id = 24L)
  void 목록_조회는_로그인한_사용자의_부모_ID를_서비스에_전달한다() throws Exception {
    given(readItemService.list(24L, 10L)).willReturn(java.util.List.of(DriveItemFixture.file(10L, "memo.txt", 24L)));

    mockMvc
        .perform(get("/api/v1/items").param("parentId", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].name").value("memo.txt"))
        .andExpect(jsonPath("$.items[0].mimeType").value("text/plain"))
        .andExpect(jsonPath("$.items[0].size").value(10))
        .andExpect(jsonPath("$.items[0].type").doesNotExist())
        .andExpect(jsonPath("$.items[0].extension").doesNotExist())
        .andExpect(jsonPath("$.items[0].trashed").value(false));
  }

  @Test
  @WithMockLoginUser(id = 24L)
  void 상세_조회는_요청한_아이템의_응답_DTO를_반환한다() throws Exception {
    given(readItemService.get(24L, 1L)).willReturn(DriveItemFixture.file(10L, "memo.txt", 24L));

    mockMvc
        .perform(get("/api/v1/items/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.itemId").value(1))
        .andExpect(jsonPath("$.name").value("memo.txt"))
        .andExpect(jsonPath("$.owner.userId").value(24))
        .andExpect(jsonPath("$.trashed").value(false));
  }

  @Test
  @WithMockLoginUser(id = 24L)
  void 휴지통_복원_요청은_로그인한_사용자와_아이템_ID를_서비스에_전달하고_204를_반환한다() throws Exception {
    given(restoreItemService.restoreAll(eq(24L), anyList()))
        .willReturn(new RestorePlacementDecision(java.util.List.of(1L), java.util.List.of(), java.util.List.of()));

    mockMvc
        .perform(
            patch("/api/v1/items/restore")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itemIds\":[1]}") )
        .andExpect(status().isNoContent());
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"itemIds\":[]}", "{\"itemIds\":null}"})
  @WithMockLoginUser(id = 24L)
  void 복원_대상_ID_목록이_없으면_400을_반환하고_서비스를_호출하지_않는다(final String body)
      throws Exception {
    mockMvc
        .perform(
            patch("/api/v1/items/restore")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(restoreItemService);
  }

  @Test
  @WithMockLoginUser(id = 24L)
  void 휴지통_이동_요청은_로그인한_사용자와_아이템_ID를_서비스에_전달하고_204를_반환한다() throws Exception {
    mockMvc
        .perform(patch("/api/v1/items/trash")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"itemIds\":[1,2]}"))
        .andExpect(status().isNoContent());

    then(trashItemService).should().trashAll(24L, java.util.List.of(1L, 2L));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"itemIds\":[]}", "{\"itemIds\":null}"})
  @WithMockLoginUser(id = 24L)
  void 휴지통_이동_대상_ID_목록이_없으면_400을_반환하고_서비스를_호출하지_않는다(final String body)
      throws Exception {
    mockMvc
        .perform(patch("/api/v1/items/trash")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isBadRequest());

    then(trashItemService).shouldHaveNoInteractions();
  }
}
