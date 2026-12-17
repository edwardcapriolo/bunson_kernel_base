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
package io.teknek.bunson.evaluator;

import io.teknek.bunson.BunsonClient;
import io.teknek.bunson.TryResult;
import io.teknek.bunson.autocomplete.AutocompleteResult;
import io.teknek.bunson.inspect.InspectResult;
import io.teknek.bunson.jvm.object.EvaluationObject;
import io.teknek.bunson.kernel.AddImportStatus;
import io.teknek.bunson.kernel.BunsonClasspath;
import io.teknek.bunson.kernel.EvaluatorParameters;
import io.teknek.bunson.kernel.ExecutionOptions;
import io.teknek.bunson.kernel.GroupName;
import io.teknek.bunson.kernel.ImportPath;
import io.teknek.bunson.kernel.Imports;
import io.teknek.bunson.kernel.PathToJar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;

public interface Evaluator {

  String BUNSON_VARIABLE_NAME = "bunson";

  Logger logger = LoggerFactory.getLogger(Evaluator.class.getName());

  void updateEvaluatorParameters(final EvaluatorParameters kernelParameters);

  AutocompleteResult autocomplete(String code, int caretPosition);

  InspectResult inspect(String code, int caretPosition);

  void killAllThreads();

  void cancelExecution(GroupName groupName);

  TryResult evaluate(EvaluationObject seo, String code);

  TryResult evaluate(EvaluationObject seo, String code, ExecutionOptions executionOptions);

  void exit();

  void resetEnvironment();

  List<Path> addJarsToClasspath(List<PathToJar> paths);

  BunsonClasspath getClasspath();

  Imports getImports();

  AddImportStatus addImport(ImportPath anImport);

  void removeImport(ImportPath anImport);

  Path getTempFolder();

  Class<?> loadClass(String clazzName) throws ClassNotFoundException;

  boolean checkIfClassExistsInClassloader(String clazzName);

  String getOutDir();

  void registerCancelHook(Hook hook);

  BunsonClient getBunson();

  void putEvaluationInToBackground();

  void startEvaluation();

  void endEvaluation();

  void interruptKernel();

  void interruptKernelDone();

  boolean isInterrupting();

  TryResult processResult(TryResult result);
}
