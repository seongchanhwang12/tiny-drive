package dev.chan.drive.app.drive;

import dev.chan.drive.app.drive.domain.*;
import dev.chan.drive.app.drive.repository.*;


import org.springframework.test.util.ReflectionTestUtils;

public class DriveFixture {

  public static Drive personalDrive(final long userId) {
    final Drive personal = Drive.personal(userId);
    ReflectionTestUtils.setField(personal, "id", 1L);
    return personal;
  }
}
