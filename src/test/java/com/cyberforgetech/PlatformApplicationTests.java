package com.cyberforgetech;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class PlatformApplicationTests {

  @Test
  void modules() {
    ApplicationModules.of(PlatformApplication.class).verify();
  }
}
