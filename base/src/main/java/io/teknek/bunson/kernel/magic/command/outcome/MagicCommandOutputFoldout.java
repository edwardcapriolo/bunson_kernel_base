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
package io.teknek.bunson.kernel.magic.command.outcome;

import io.teknek.bunson.TryResult;
import io.teknek.bunson.jvm.object.SimpleEvaluationObject;
import io.teknek.bunson.kernel.KernelFunctionality;
import io.teknek.bunson.kernel.MessageCreatorService;
import io.teknek.bunson.message.Message;
import io.teknek.bunson.mimetype.MIMEContainer;
import io.teknek.bunson.widget.BxHTML;
import io.teknek.bunson.widget.Foldout;

import java.util.Optional;

import static io.teknek.bunson.util.Preconditions.checkNotNull;

public class MagicCommandOutputFoldout implements MagicCommandOutcomeItem {

  private final MIMEContainer mineContainer;
  private Status status;
  private String header;
  private MessageCreatorService messageCreatorService;

  public MagicCommandOutputFoldout(Status status, String text, String header, MessageCreatorService messageCreatorService) {
    this.mineContainer = MIMEContainer.HTML(checkNotNull(text));
    this.status = checkNotNull(status);
    this.header = header;
    this.messageCreatorService = messageCreatorService;
  }

  @Override
  public Optional<MIMEContainer> getMIMEContainer() {
    return Optional.of(this.mineContainer);
  }

  @Override
  public Status getStatus() {
    return this.status;
  }

  @Override
  public TryResult getResult() {
    return null;
  }

  @Override
  public SimpleEvaluationObject getSimpleEvaluationObject() {
    return null;
  }

  @Override
  public void sendRepliesWithStatus(KernelFunctionality kernel, Message message, int executionCount) {
    if (getStatus().equals(Status.OK)) {
      sendHTML(message);
      kernel.send(messageCreatorService.buildReplyWithOkStatus(message, executionCount));
    } else {
      sendHTML(message);
      kernel.send(messageCreatorService.buildReplyWithErrorStatus(message, executionCount));
    }
  }

  private void sendHTML(Message message) {
    Foldout.FoldoutOption foldoutOption = new Foldout.FoldoutOption();
    foldoutOption.headerLabel = this.header;
    Foldout value = new Foldout(message, foldoutOption);
    BxHTML content = new BxHTML(message);
    content.setValue(getMIMEContainer().get().getData());
    value.add(content);
    value.display();
  }

  @Override
  public void sendMagicCommandOutcome(KernelFunctionality kernel, Message message, int executionCount) {
    sendHTML(message);
  }
}
