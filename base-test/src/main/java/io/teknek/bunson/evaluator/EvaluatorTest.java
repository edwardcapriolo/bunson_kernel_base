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
import io.teknek.bunson.CodeCell;
import io.teknek.bunson.TryResult;
import io.teknek.bunson.autocomplete.AutocompleteResult;
import io.teknek.bunson.inspect.InspectResult;
import io.teknek.bunson.jvm.classloader.BunsonUrlClassLoader;
import io.teknek.bunson.jvm.object.EvaluationObject;
import io.teknek.bunson.jvm.threads.CellExecutor;
import io.teknek.bunson.kernel.CacheFolderFactory;
import io.teknek.bunson.kernel.Classpath;
import io.teknek.bunson.kernel.EvaluatorParameters;
import io.teknek.bunson.kernel.ExecutionOptions;
import io.teknek.bunson.kernel.GroupName;
import io.teknek.bunson.kernel.ImportPath;
import io.teknek.bunson.kernel.Imports;
import io.teknek.bunson.kernel.PathToJar;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.SynchronousQueue;

public class EvaluatorTest extends BaseEvaluator {


  public static final EvaluatorParameters KERNEL_PARAMETERS = new EvaluatorParameters(new HashMap());
  private EvaluationObject seo;
  private String code;
  private boolean killAllThreads;
  private boolean cancelExecution;
  private boolean exit;
  private Classpath classpath = new Classpath();
  private Imports imports = new Imports(new ArrayList<>());
  private int resetEnvironmentCounter = 0;
  private BunsonUrlClassLoader loader = new BunsonUrlClassLoader(Thread.currentThread().getContextClassLoader());

  public EvaluatorTest() {
    this(new BeakexClientTestImpl());
  }

  public EvaluatorTest(BunsonClient bunsonXClient) {
    this("idEvaluatorTest", "sIdEvaluatorTest", TestBunsonCellExecutor.cellExecutor(), KERNEL_PARAMETERS, bunsonXClient);
  }

  public EvaluatorTest(String id, String sId, CellExecutor cellExecutor, EvaluatorParameters kernelParameters, BunsonClient bunsonXClient) {
    super(id,
            sId,
            cellExecutor,
            getTestTempFolderFactory(),
            kernelParameters,
            bunsonXClient,
            new MagicCommandAutocompletePatternsMock(),
            new ClasspathScannerMock(),
            new BxInspectMock());
  }

  @Override
  public ClassLoader getClassLoader() {
    return loader;
  }

  public static TempFolderFactory getTestTempFolderFactory() {
    return new TempFolderFactory() {
      @Override
      public Path createTempFolder() {
        Path path;
        try {
          path = Files.createTempDirectory(EvaluatorBaseTest.TEMP_DIR_NAME);
          path.toFile().deleteOnExit();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        return path;
      }
    };
  }

  public static CacheFolderFactory getCacheFolderFactory() {
    return new CacheFolderFactory() {
      @Override
      public Path getCache() {
        return getTestTempFolderFactory().createTempFolder();
      }
    };
  }


  @Override
  public AutocompleteResult autocomplete(String code, int caretPosition) {
    return new AutocompleteResult(new ArrayList<>(), 0);
  }


  @Override
  public InspectResult inspect(String code, int caretPosition) {
    return new InspectResult("", 0);
  }

  @Override
  public void killAllThreads() {
    killAllThreads = true;
  }

  @Override
  public void cancelExecution(GroupName groupName) {
    cancelExecution = true;
  }

  @Override
  public TryResult evaluate(EvaluationObject seo, String code) {
    this.seo = seo;
    this.code = code;
    return TryResult.createResult(seo.getPayload());
  }

  @Override
  public TryResult evaluate(EvaluationObject seo, String code, ExecutionOptions executionOptions) {
    return evaluate(seo, code);
  }

  @Override
  public void exit() {
    exit = true;
    removeTempFolder();
  }

  private void removeTempFolder() {
    try {
      FileUtils.deleteQuietly(new File(getTempFolder().toString()));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Classpath getClasspath() {
    return this.classpath;
  }

  @Override
  public void resetEnvironment() {
    this.resetEnvironmentCounter++;
  }

  @Override
  protected void doResetEnvironment() {
  }

  public EvaluationObject getSeo() {
    return seo;
  }

  public String getCode() {
    return code;
  }

  public boolean isCallKillAllThreads() {
    return killAllThreads;
  }

  public boolean isCallCancelExecution() {
    return cancelExecution;
  }

  public boolean isCallExit() {
    return exit;
  }

  @Override
  protected void addJarToClassLoader(PathToJar pathToJar) {
    classpath.add(pathToJar);
    this.loader.addJar(pathToJar);
  }

  @Override
  protected void addImportToClassLoader(ImportPath anImport) {
    imports.add(anImport, loader);
  }

  @Override
  protected boolean removeImportPath(ImportPath anImport) {
    return imports.remove(anImport);
  }

  @Override
  public Imports getImports() {
    return imports;
  }

  public int getResetEnvironmentCounter() {
    return resetEnvironmentCounter;
  }

  public static class BeakexClientTestImpl implements BunsonClient {

    private String lastRunByTag;
    private HashMap<String, Object> variables = new HashMap<>();

    @Override
    public void showProgressUpdate(String message, int progress) {

    }

    @Override
    public void delBunson() {

    }

    @Override
    public String update(String name, Object value) {
      return null;
    }

    @Override
    public Object set(String name, Object value) {
      variables.put(name, value);
      return value;
    }

    @Override
    public Object get(String name) {
      return variables.get(name);
    }

    @Override
    public SynchronousQueue<Object> getMessageQueue(String channel) {
      return null;
    }

    @Override
    public List<CodeCell> getCodeCells(String tagFilter) {
      return null;
    }

    @Override
    public void runByTag(String tag) {
      lastRunByTag = tag;
    }

    @Override
    public String getContext() {
      return null;
    }

    @Override
    public String urlArg(String argName) {
      return null;
    }

    public String getLastRunByTag() {
      return lastRunByTag;
    }
  }

}
