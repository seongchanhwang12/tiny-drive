package dev.chan.drive.app.item;

import dev.chan.drive.app.item.controller.*;
import dev.chan.drive.app.item.service.*;
import dev.chan.drive.app.item.domain.*;
import dev.chan.drive.app.item.repository.*;


import dev.chan.drive.app.storage.PresignedUpload;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Instant;
import java.util.Map;

public class PresignUploadFixture {
  public static PresignedUpload putUrl() throws MalformedURLException {
    return new PresignedUpload(
        URI.create("https://example.com/upload").toURL(),
        Map.of("Content-Type", "application/octet-stream"),
        Instant.now().plusSeconds(3600));
  }
}
