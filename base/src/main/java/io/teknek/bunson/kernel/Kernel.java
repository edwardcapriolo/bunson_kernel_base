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

import io.teknek.bunson.BunsonDefaultDisplayers;
import io.teknek.bunson.CommRepository;
import io.teknek.bunson.DisplayerDataMapper;
import io.teknek.bunson.TryResult;
import io.teknek.bunson.autocomplete.AutocompleteResult;
import io.teknek.bunson.evaluator.BaseEvaluator;
import io.teknek.bunson.evaluator.Evaluator;
import io.teknek.bunson.evaluator.Hook;
import io.teknek.bunson.handler.Handler;
import io.teknek.bunson.handler.KernelHandler;
import io.teknek.bunson.inspect.InspectResult;
import io.teknek.bunson.jvm.object.EvaluationObject;
import io.teknek.bunson.kernel.comm.Comm;
import io.teknek.bunson.kernel.handler.CommOpenHandler;
import io.teknek.bunson.kernel.handler.ExecuteRequestHandler;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfiguration;
import io.teknek.bunson.kernel.magic.command.MagicCommandType;
import io.teknek.bunson.kernel.msg.JupyterMessages;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.kernel.restserver.BunsonServer;
import io.teknek.bunson.kernel.threads.ExecutionResultSender;
import io.teknek.bunson.kernel.threads.ResultSender;
import io.teknek.bunson.message.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.teknek.bunson.kernel.KernelSignalHandler.addSigIntHandler;
import static java.util.Collections.singletonList;

public abstract class Kernel implements KernelFunctionality {

  private static final Logger logger = LoggerFactory.getLogger(Kernel.class);

  private static String OS = System.getProperty("os.name").toLowerCase();
  public static boolean showNullExecutionResult = true;
  private final CloseKernelAction closeKernelAction;

  private String sessionId;
  private KernelSocketsFactory kernelSocketsFactory;
  private KernelHandlers handlers;
  private ResultSender executionResultSender;
  private Evaluator evaluator;
  private KernelSockets kernelSockets;
  private List<MagicCommandType> magicCommandTypes;
  private CacheFolderFactory cacheFolderFactory;
  private CustomMagicCommandsFactory customMagicCommands;
  private Map<String, MagicKernelManager> magicKernels;
  private Map<String, String> commKernelMapping;
  private CommRepository commRepository;
  private BunsonServer bunsonXServer;
  private BunsonJson bunsonXJson;
  private MagicCommandConfiguration magicCommandConfiguration;

  public Kernel(final String sessionId,
                final Evaluator evaluator,
                Configuration configuration) {
    KernelManager.register(this);
    this.sessionId = sessionId;
    this.cacheFolderFactory = configuration.getCacheFolderFactory();
    this.kernelSocketsFactory = configuration.getKernelSocketsFactory();
    this.closeKernelAction = configuration.getCloseKernelAction();
    this.customMagicCommands = configuration.getCustomMagicCommands();
    this.commRepository = configuration.getCommRepository();
    this.bunsonXServer = configuration.getBunsonServer();
    this.bunsonXJson = configuration.getBunsonJson();
    this.executionResultSender = new ExecutionResultSender(this, MessageCreator.get());
    this.evaluator = evaluator;
    this.handlers = new KernelHandlers(this, getCommOpenHandler(this), getKernelInfoHandler(this));
    this.magicKernels = new HashMap<>();
    this.commKernelMapping = new HashMap<>();
    this.magicCommandConfiguration = configuration.getMagicCommandConfiguration();
    createMagicCommands();
    DisplayerDataMapper.init();
    configureSignalHandler();
    initJvmRepr();
    configuration.getRuntimetools().configRuntimeJars(this);
  }

  @Override
  public void startEvaluation() {
    this.evaluator.startEvaluation();
  }

  @Override
  public void endEvaluation() {
    this.evaluator.endEvaluation();
  }

  @Override
  public MagicCommandConfiguration magicCommandConfiguration() {
    return magicCommandConfiguration;
  }

  public abstract CommOpenHandler getCommOpenHandler(Kernel kernel);

  public abstract KernelHandler<Message> getKernelInfoHandler(Kernel kernel);

  @Override
  public void run() {
    logger.debug("Jupyter kernel starting.");
    this.kernelSockets = kernelSocketsFactory.create(this, this::closeComms);
    this.kernelSockets.start();
    try {
      this.kernelSockets.join();
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    } finally {
      doExit();
      logger.debug("Jupyter kernel shoutdown.");
    }
  }

  private void doExit() {
    doExitOnKernelManager();
    this.evaluator.exit();
    this.handlers.exit();
    this.executionResultSender.exit();
    this.closeKernelAction.close();
  }

  private void doExitOnKernelManager() {
    for (MagicKernelManager manager : magicKernels.values()) {
      manager.exit();
    }
  }

  private void closeComms() {
    this.commRepository.closeComms();
  }

  public static boolean isWindows() {
    return OS.contains("win");
  }

  public void updateEvaluatorParameters(final EvaluatorParameters kernelParameters) {
    evaluator.updateEvaluatorParameters(kernelParameters);
  }

  @Override
  public void interruptKernel() {
    evaluator.interruptKernel();
    ExecuteRequestHandler executeRequestHandler = handlers.getExecuteRequestHandler();
    executeRequestHandler.interruptKernel();
  }

  @Override
  public void interruptKernelDone() {
    evaluator.interruptKernelDone();
  }

  @Override
  public boolean isInterrupting() {
    return evaluator.isInterrupting();
  }

  @Override
  public void cancelExecution(GroupName groupName) {
    evaluator.cancelExecution(groupName);
  }

  public boolean isCommPresent(String hash) {
    return this.commRepository.isCommPresent(hash);
  }

  public Set<String> getCommHashSet() {
    return commRepository.getCommHashSet();
  }

  public void addComm(String hash, Comm commObject) {
    commRepository.addComm(hash, commObject);
  }

  public Comm getComm(String hash) {
    return commRepository.getComm(hash);
  }

  public void removeComm(String hash) {
    commRepository.removeComm(hash);
  }

  public void publish(List<Message> message) {
    this.kernelSockets.publish(message);
  }

  public void send(Message message) {
    this.kernelSockets.send(message);
  }

  public String sendStdIn(Message message) {
    return this.kernelSockets.sendStdIn(message);
  }

  public Handler<Message> getHandler(JupyterMessages type) {
    return handlers.get(type);
  }

  public String getSessionId() {
    return sessionId;
  }

  public ResultSender getExecutionResultSender() {
    return executionResultSender;
  }

  private void configureSignalHandler() {
    if (!isWindows()) {
      addSigIntHandler();
    }
  }

  @Override
  public TryResult executeCode(String code, EvaluationObject seo) {
    return this.evaluator.evaluate(seo, code);
  }

  @Override
  public TryResult executeCode(String code, EvaluationObject seo, ExecutionOptions executionOptions) {
    return this.evaluator.evaluate(seo, code, executionOptions);
  }

  @Override
  public AutocompleteResult autocomplete(String code, int cursorPos) {
    return this.evaluator.autocomplete(code, cursorPos);
  }

  @Override
  public InspectResult inspect(String code, int cursorPos) {
    return this.evaluator.inspect(code, cursorPos);
  }

  @Override
  public List<Path> addJarsToClasspath(List<PathToJar> paths) {
    return this.evaluator.addJarsToClasspath(paths);
  }

  @Override
  public void sendBusyMessage(Message message) {
    publish(singletonList(MessageCreator.get().createBusyMessage(message)));
  }

  @Override
  public void sendIdleMessage(Message message) {
    publish(singletonList(MessageCreator.get().createIdleMessage(message)));
  }

  @Override
  public BunsonClasspath getClasspath() {
    return this.evaluator.getClasspath();
  }

  @Override
  public Imports getImports() {
    return this.evaluator.getImports();
  }

  @Override
  public AddImportStatus addImport(ImportPath anImport) {
    return this.evaluator.addImport(anImport);
  }

  @Override
  public void removeImport(ImportPath anImport) {
    this.evaluator.removeImport(anImport);
  }

  @Override
  public Path getTempFolder() {
    return evaluator.getTempFolder();
  }

  @Override
  public Path getCacheFolder() {
    return cacheFolderFactory.getCache();
  }

  @Override
  public Class<?> loadClass(String clazzName) throws ClassNotFoundException {
    return evaluator.loadClass(clazzName);
  }

  @Override
  public List<MagicCommandType> getMagicCommandTypes() {
    return new ArrayList<>(magicCommandTypes);
  }

  private void createMagicCommands() {
    this.magicCommandTypes = magicCommandConfiguration.createDefaults(this);
    customMagicCommands.customMagicCommands(this).forEach(this::registerMagicCommandType);
    configureMagicCommands();
  }

  protected void configureMagicCommands() {
  }

  @Override
  public void registerMagicCommandType(MagicCommandType magicCommandType) {
    this.magicCommandTypes.add(magicCommandType);
  }

  private void initJvmRepr() {
    BunsonDefaultDisplayers.registerDefaults();
    configureJvmRepr();
  }

  protected void configureJvmRepr() {
  }

  @Override
  public String getOutDir() {
    return evaluator.getOutDir();
  }

  @Override
  public void registerCancelHook(Hook hook) {
    evaluator.registerCancelHook(hook);
  }

  @Override
  public PythonEntryPoint getPythonEntryPoint(String kernelName) throws NoSuchKernelException {
    MagicKernelManager manager = magicKernels.get(kernelName);
    if (manager == null) {
      manager = new MagicKernelManager(kernelName, evaluator.getBunson().getContext());
      magicKernels.put(kernelName, manager);
    }
    return manager.getPythonEntryPoint();
  }

  @Override
  public MagicKernelManager getManagerByCommId(String commId) {
    String kernelName = commKernelMapping.get(commId);
    return magicKernels.get(kernelName);
  }

  @Override
  public void addCommIdManagerMapping(String commId, String kernel) {
    commKernelMapping.put(commId, kernel);
  }

  public void putEvaluationInToBackground() {
    evaluator.putEvaluationInToBackground();
  }

  @Override
  public BunsonServer getBunsonServer() {
    return bunsonXServer.get(this);
  }

  @Override
  public boolean checkIfClassExistsInClassloader(String clazzName) {
    return this.evaluator.checkIfClassExistsInClassloader(clazzName);
  }

  @Override
  public BunsonJson getBunsonJson() {
    return this.bunsonXJson;
  }

}
