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
package io.teknek.bunson.kernel;

import io.teknek.bunson.TryResult;
import io.teknek.bunson.autocomplete.AutocompleteResult;
import io.teknek.bunson.evaluator.Hook;
import io.teknek.bunson.handler.Handler;
import io.teknek.bunson.inspect.InspectResult;
import io.teknek.bunson.jvm.object.EvaluationObject;
import io.teknek.bunson.kernel.comm.Comm;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfiguration;
import io.teknek.bunson.kernel.magic.command.MagicCommandType;
import io.teknek.bunson.kernel.msg.JupyterMessages;
import io.teknek.bunson.kernel.restserver.BunsonServer;
import io.teknek.bunson.kernel.threads.ResultSender;
import io.teknek.bunson.message.Message;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public interface KernelFunctionality {

  void publish(List<Message> message);

  void addComm(String commId, Comm comm);

  void removeComm(String commId);

  void send(Message message);

  String sendStdIn(Message message);

  String getSessionId();

  ResultSender getExecutionResultSender();

  Comm getComm(String string);

  boolean isCommPresent(String string);

  Set<String> getCommHashSet();

  void updateEvaluatorParameters(EvaluatorParameters kernelParameters);

  void cancelExecution(GroupName groupName);

  void interruptKernel();

  void interruptKernelDone();

  boolean isInterrupting();

  Handler<Message> getHandler(JupyterMessages type);

  void run();

  TryResult executeCode(String code, EvaluationObject seo);

  TryResult executeCode(String code, EvaluationObject seo, ExecutionOptions executionOptions);

  AutocompleteResult autocomplete(String code, int cursorPos);

  InspectResult inspect(String code, int cursorPos);

  void sendBusyMessage(Message message);

  void sendIdleMessage(Message message);

  List<Path> addJarsToClasspath(List<PathToJar> paths);

  BunsonClasspath getClasspath();

  Imports getImports();

  AddImportStatus addImport(ImportPath anImport);

  void removeImport(ImportPath anImport);

  List<MagicCommandType> getMagicCommandTypes();

  Path getTempFolder();

  Path getCacheFolder();

  Class<?> loadClass(String clazzName) throws ClassNotFoundException;

  boolean checkIfClassExistsInClassloader(String clazzName);

  void registerMagicCommandType(MagicCommandType magicCommandType);

  String getOutDir();

  void registerCancelHook(Hook hook);

  PythonEntryPoint getPythonEntryPoint(String kernelName) throws NoSuchKernelException;

  MagicKernelManager getManagerByCommId(String commId);

  void addCommIdManagerMapping(String commId, String kernel);

  void putEvaluationInToBackground();

  BunsonServer getBunsonServer();

  MagicCommandConfiguration magicCommandConfiguration();

  BunsonJson getBunsonJson();

  void startEvaluation();

  void endEvaluation();

}
