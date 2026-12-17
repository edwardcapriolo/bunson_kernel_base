/*
 *  Copyright 2017 TWO SIGMA OPEN SOURCE, LLC
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.teknek.bunson.jvm.threads;

import io.teknek.bunson.jvm.object.Configuration;
import io.teknek.bunson.jvm.object.EvaluationObject;
import io.teknek.bunson.jvm.object.SimpleEvaluationObject;
import io.teknek.bunson.kernel.threads.ResultSender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.teknek.bunson.MessageFactorTest.commMsg;
import static org.assertj.core.api.Assertions.assertThat;

public class BunsonStdOutErrHandlerTest {

  private static SimpleEvaluationObject seo;
  private SimpleOutputHandlerMock stdout;
  private SimpleErrHandlerMock stderr;

  @BeforeEach
  public void setUp() throws Exception {
    BunsonStdInOutErrHandler.init();
    stdout = new SimpleOutputHandlerMock();
    stderr = new SimpleErrHandlerMock();
    seo = new SimpleEvaluationObject("code", seo -> new Configuration(new BunsonInputHandlerMock(), stdout, stderr, new ResultSenderMock(), commMsg(), 1));
    seo.setOutputHandler();
  }

  @AfterEach
  public void tearDownClass() throws Exception {
    seo.clrOutputHandler();
    BunsonStdInOutErrHandler.fini();
  }

  @Test
  public void shouldHandleStdout() throws Exception {
    //given
    //when
    System.out.print("Hello");
    //then
    assertThat(stdout.text).isNotEmpty();
  }

  @Test
  public void shouldHandleStderr() throws Exception {
    //given
    //when
    System.err.print("Error");
    //then
    assertThat(stderr.text).isNotEmpty();
  }

  static class SimpleOutputHandlerMock implements BunsonOutputHandler {

    private String text;

    @Override
    public void write(String b) {
      this.text = b;
    }
  }

  static class SimpleErrHandlerMock implements BunsonOutputHandler {

    private String text;

    @Override
    public void write(String b) {
      this.text = b;
    }
  }

  static class BunsonInputHandlerMock implements BunsonInputHandler {

    @Override
    public int read() {
      return 0;
    }
  }

  static class ResultSenderMock implements ResultSender {
    @Override
    public void update(EvaluationObject seo) {
    }

    @Override
    public void exit() {

    }
  }

}
