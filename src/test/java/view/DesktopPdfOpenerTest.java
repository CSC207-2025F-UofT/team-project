package view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.GraphicsEnvironment;
import org.junit.jupiter.api.Test;

class DesktopPdfOpenerTest {

  @Test
  void reportsThatPdfsCannotBeOpenedWithoutDesktop() throws Exception {
    assumeTrue(GraphicsEnvironment.isHeadless());

    assertFalse(new DesktopPdfOpener().open(new byte[] {1}));
  }
}
