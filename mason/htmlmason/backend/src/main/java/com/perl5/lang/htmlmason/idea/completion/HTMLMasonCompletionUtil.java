/*
 * Copyright 2015-2025 Alexandr Evstigneev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.perl5.lang.htmlmason.idea.completion;

import com.perl5.lang.htmlmason.HTMLMasonUtil;
import com.perl5.lang.htmlmason.filetypes.HTMLMasonFileType;
import com.perl5.lang.htmlmason.parser.psi.HTMLMasonCompositeElement;
import com.perl5.lang.htmlmason.parser.psi.HTMLMasonParametrizedEntity;
import com.perl5.lang.htmlmason.parser.psi.HTMLMasonSubcomponentDefitnition;
import com.perl5.lang.htmlmason.parser.psi.impl.HTMLMasonFileImpl;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.editor.completion.CompletionResultSet;
import consulo.language.editor.completion.lookup.LookupElementBuilder;
import consulo.language.icon.IconDescriptorUpdaters;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.project.Project;
import consulo.util.lang.StringUtil;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.util.VirtualFileUtil;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

import static com.perl5.lang.htmlmason.HTMLMasonSyntaxElements.*;

public final class HTMLMasonCompletionUtil {
  private HTMLMasonCompletionUtil() {
  }

  public static void fillWithComponentSlugs(@NotNull CompletionResultSet resultSet) {
    resultSet.addElement(LookupElementBuilder.create(COMPONENT_SLUG_PARENT));
    resultSet.addElement(LookupElementBuilder.create(COMPONENT_SLUG_SELF));
    resultSet.addElement(LookupElementBuilder.create(COMPONENT_SLUG_REQUEST));
  }

  @RequiredReadAction
  public static void fillWithSubcomponents(@NotNull CompletionResultSet resultSet, @NotNull HTMLMasonFileImpl component) {
    for (HTMLMasonCompositeElement element : component.getSubComponentsDefinitions()) {
      assert element instanceof HTMLMasonSubcomponentDefitnition;

      String name = ((HTMLMasonSubcomponentDefitnition)element).getName();
      if (name != null) {
        resultSet.addElement(LookupElementBuilder
                               .create(element, name)
                               .withIcon(IconDescriptorUpdaters.getIcon(element, 0))
                               .withTailText(HTMLMasonUtil.getArgumentsListAsString((HTMLMasonParametrizedEntity)element))
        );
      }
    }
  }

  public static void fillWithMethods(final @NotNull CompletionResultSet resultSet, @NotNull HTMLMasonFileImpl component) {
    HTMLMasonUtil.processMethodDefinitionsInThisOrParents(component, element -> {
      String name = element.getName();
      if (name != null) {
        resultSet.addElement(LookupElementBuilder
                               .create(element, name)
                               .withIcon(IconDescriptorUpdaters.getIcon(element, 0))
                               .withTailText(HTMLMasonUtil.getArgumentsListAsString(element))
        );
      }
      return true;
    });
  }

  public static void fillWithRelativeSubcomponents(@NotNull CompletionResultSet resultSet,
                                                   @NotNull Project project,
                                                   @NotNull HTMLMasonFileImpl component) {
    VirtualFile containingFile = HTMLMasonUtil.getComponentVirtualFile(component);
    VirtualFile root;
    if (containingFile != null && (root = containingFile.getParent()) != null) {
      VirtualFileUtil.processFilesRecursively(root, new ComponentsFilesCollector("", root, resultSet, project));
    }
  }

  public static void fillWithAbsoluteSubcomponents(final @NotNull CompletionResultSet resultSet, @NotNull Project project) {
    for (VirtualFile componentRoot : HTMLMasonUtil.getComponentRoots(project)) {
      VirtualFileUtil.processFilesRecursively(componentRoot, new ComponentsFilesCollector("/", componentRoot, resultSet, project));
    }
  }

  protected static class ComponentsFilesCollector implements Predicate<VirtualFile> {
    private final String myPrefix;
    private final CompletionResultSet myResultSet;
    private final VirtualFile myRoot;
    private final PsiManager myManager;

    public ComponentsFilesCollector(@NotNull String myPrefix,
                                    @NotNull VirtualFile root,
                                    @NotNull CompletionResultSet resultSet,
                                    Project project) {
      this.myPrefix = myPrefix;
      myResultSet = resultSet;
      myRoot = root;
      myManager = PsiManager.getInstance(project);
    }

    @Override
    @RequiredReadAction
    public boolean test(VirtualFile virtualFile) {
      if (virtualFile.getFileType() == HTMLMasonFileType.INSTANCE) {
        String relPath = VirtualFileUtil.getRelativePath(virtualFile, myRoot);
        if (StringUtil.isNotEmpty(relPath)) {
          LookupElementBuilder newElement = LookupElementBuilder
            .create(virtualFile, myPrefix + relPath)
            .withIcon(HTMLMasonFileType.INSTANCE.getIcon());

          PsiFile file = myManager.findFile(virtualFile);

          if (file instanceof HTMLMasonFileImpl) {
            newElement = newElement.withTailText(HTMLMasonUtil.getArgumentsListAsString((HTMLMasonParametrizedEntity)file));
          }

          myResultSet.addElement(newElement);
        }
      }
      return true;
    }
  }
}
