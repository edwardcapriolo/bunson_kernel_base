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

package io.teknek.bunson.chart.actions;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.chart.KeyboardCodes;
import io.teknek.bunson.chart.xychart.plotitem.Bars;
import io.teknek.bunson.chart.xychart.plotitem.XYGraphics;
import io.teknek.bunson.kernel.KernelManager;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static io.teknek.bunson.MessageFactorTest.commMsg;

public class GraphicsActionTest {

  private XYGraphics xyGraphics;
  private GraphicsActionListenerStub actionListener;
  private KernelTest kernel;

  @BeforeEach
  public void setUp() throws Exception {
    kernel = KernelTestFactory.getKernel();
    KernelManager.register(kernel);
    xyGraphics = new Bars();
    xyGraphics.setX(Arrays.asList(10, 20));
    xyGraphics.setY(Arrays.asList(10, 20));
    xyGraphics.setDisplayName("test display name");
    actionListener = new GraphicsActionListenerStub();
  }


  @AfterEach
  public void tearDown() throws Exception {
    kernel.exit();
  }

  @Test
  public void xyGraphicsOnClick_shouldExecuteActionListener() {
    //given
    xyGraphics.onClick(actionListener);
    //when
    xyGraphics.fireClick(new XYGraphicsActionObject(), commMsg());
    //then
    Assertions.assertThat(actionListener.getActionObject()).isNotNull();
    Assertions.assertThat(actionListener.getActionObject().getGraphics())
        .isEqualTo(xyGraphics);
  }

  @Test
  public void xyGraphicsOnKeyByString_shouldExecuteActionListener2() {
    //given
    xyGraphics.onKey("CTRL", actionListener);
    //when
    xyGraphics.fireOnKey("CTRL", new XYGraphicsActionObject(), commMsg());
    //then
    Assertions.assertThat(actionListener.getActionObject()).isNotNull();
    Assertions.assertThat(actionListener.getActionObject().getGraphics())
        .isEqualTo(xyGraphics);
  }

  @Test
  public void xyGraphicsOnKeByKeyboardCode_shouldExecuteActionListener2() {
    //given
    xyGraphics.onKey(KeyboardCodes.CTRL, actionListener);
    //when
    xyGraphics.fireOnKey(KeyboardCodes.CTRL.name(), new XYGraphicsActionObject(), commMsg());
    //then
    Assertions.assertThat(actionListener.getActionObject()).isNotNull();
    Assertions.assertThat(actionListener.getActionObject().getGraphics())
        .isEqualTo(xyGraphics);
  }

  class GraphicsActionListenerStub implements GraphicsActionListener{
    private GraphicsActionObject actionObject;

    @Override
    public void execute(GraphicsActionObject actionObject) {
      this.actionObject = actionObject;
    }

    public GraphicsActionObject getActionObject() {
      return actionObject;
    }
  }

}
