/*
 *  Copyright 2018 TWO SIGMA OPEN SOURCE, LLC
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
package io.teknek.bunson.widget;

import io.teknek.bunson.Display;
import io.teknek.bunson.kernel.KernelManager;
import io.teknek.bunson.kernel.comm.Buffer;
import io.teknek.bunson.kernel.comm.BxComm;
import io.teknek.bunson.message.Message;
import io.teknek.bunson.mimetype.MIMEContainer;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

import static io.teknek.bunson.evaluator.InternalVariable.getParentHeader;
import static io.teknek.bunson.kernel.comm.Comm.DATA;
import static io.teknek.bunson.kernel.comm.Comm.METADATA;
import static io.teknek.bunson.kernel.msg.JupyterMessages.DISPLAY_DATA;
import static java.util.Collections.singletonList;

public class MIMEDisplayMethodManager {

  private static MIMEDisplayMethodManager instance = new MIMEDisplayMethodManager();

  private Display.MIMEContainerDisplayMethodStrategy defaultDisplayMimeMethodStrategy = new DefaultMIMEContainerDisplayMethodStrategy();
  private Display.MIMEContainerDisplayMethodStrategy displayMimeMethodStrategy = defaultDisplayMimeMethodStrategy;

  private MIMEDisplayMethodManager() {
  }

  public static MIMEDisplayMethodManager getInstance() {
    return instance;
  }

  public void display(List<MIMEContainer> mimeContainers) {
    this.displayMimeMethodStrategy.display(mimeContainers);
  }

  public void setDefaultDisplayMethod() {
    this.displayMimeMethodStrategy = defaultDisplayMimeMethodStrategy;
  }

  public void defineDisplayMethod(Display.MIMEContainerDisplayMethodStrategy mimeContainerDisplayMethodStrategy) {
    this.displayMimeMethodStrategy = mimeContainerDisplayMethodStrategy;
  }

  public static class DefaultMIMEContainerDisplayMethodStrategy implements Display.MIMEContainerDisplayMethodStrategy {
    @Override
    public void display(List<MIMEContainer> mimeContainers) {
      HashMap<String, Serializable> content = new HashMap<>();
      HashMap<String, Object> data = new HashMap<>();
      mimeContainers.forEach(x -> data.put(x.getMime().asString(), x.getData()));
      content.put(DATA, data);
      content.put(METADATA, new HashMap<>());
      Message message = BxComm.messageMessage(DISPLAY_DATA, Buffer.EMPTY, content, getParentHeader());
      KernelManager.get().publish(singletonList(message));
    }
  }
}
