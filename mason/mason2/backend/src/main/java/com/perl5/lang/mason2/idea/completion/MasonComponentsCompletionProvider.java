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
package com.perl5.lang.mason2.idea.completion;

import com.perl5.lang.htmlmason.MasonCoreUtil;
import com.perl5.lang.mason2.Mason2Util;
import com.perl5.lang.mason2.filetypes.MasonPurePerlComponentFileType;
import com.perl5.lang.mason2.psi.impl.MasonFileImpl;
import com.perl5.lang.perl.idea.completion.providers.PerlCompletionProvider;
import com.perl5.lang.perl.psi.PerlString;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.editor.completion.CompletionInitializationContext;
import consulo.language.editor.completion.CompletionParameters;
import consulo.language.editor.completion.CompletionResultSet;
import consulo.language.editor.completion.lookup.LookupElementBuilder;
import consulo.language.psi.ElementManipulators;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.util.ProcessingContext;
import consulo.project.Project;
import consulo.util.lang.StringUtil;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.fileType.FileType;
import consulo.virtualFileSystem.util.VirtualFileUtil;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

public class MasonComponentsCompletionProvider extends PerlCompletionProvider {
  @Override
  @RequiredReadAction
  public void addCompletions(@NotNull CompletionParameters parameters,
                                @NotNull ProcessingContext context,
                                @NotNull CompletionResultSet result) {
    PsiElement position = parameters.getPosition();
    PsiElement parent = position.getParent();

    if (parent instanceof PerlString) {
      Project project = position.getProject();

      String fullPrefix = ElementManipulators.getValueText(parent)
        .replace(CompletionInitializationContext.DUMMY_IDENTIFIER, "")
        .replace(CompletionInitializationContext.DUMMY_IDENTIFIER_TRIMMED, "");
      result = result.withPrefixMatcher(fullPrefix);

      final CompletionResultSet finalResultSet = result;

      PsiFile psiFile = position.getContainingFile();
      if (psiFile instanceof MasonFileImpl) {
        final VirtualFile containingFile = MasonCoreUtil.getContainingVirtualFile(psiFile);
        VirtualFile containingDir;
        if (containingFile != null && (containingDir = containingFile.getParent()) != null) {
          VirtualFileUtil.processFilesRecursively(containingDir, new MasonRootsProcessor(containingDir) {
            @Override
            public boolean test(VirtualFile virtualFile) {
              FileType fileType = virtualFile.getFileType();
              if (fileType instanceof MasonPurePerlComponentFileType && !containingFile.equals(virtualFile)) {
                String relativePath = VirtualFileUtil.getRelativePath(virtualFile, getRoot());
                if (StringUtil.isNotEmpty(relativePath)) {
                  finalResultSet.addElement(LookupElementBuilder
                                              .create(virtualFile, relativePath)
                                              .withIcon(fileType.getIcon())
                  );
                }
              }
              return true;
            }
          });
        }
      }


      for (VirtualFile componentRoot : Mason2Util.getComponentRoots(project)) {
        VirtualFileUtil.processFilesRecursively(componentRoot, new MasonRootsProcessor(componentRoot) {
          @Override
          public boolean test(VirtualFile virtualFile) {
            FileType fileType = virtualFile.getFileType();
            if (fileType instanceof MasonPurePerlComponentFileType) {
              String relativePath = VirtualFileUtil.getRelativePath(virtualFile, getRoot());
              if (StringUtil.isNotEmpty(relativePath)) {
                finalResultSet.addElement(LookupElementBuilder
                                            .create(virtualFile, "/" + relativePath)
                                            .withIcon(fileType.getIcon())
                );
              }
            }
            return true;
          }
        });
      }
    }
  }

  public abstract static class MasonRootsProcessor implements Predicate<VirtualFile> {
    private final VirtualFile myRoot;

    public MasonRootsProcessor(VirtualFile myRoot) {
      this.myRoot = myRoot;
    }

    public VirtualFile getRoot() {
      return myRoot;
    }
  }
}
