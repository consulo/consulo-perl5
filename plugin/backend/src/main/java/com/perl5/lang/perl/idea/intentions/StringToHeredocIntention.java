/*
 * Copyright 2015-2024 Alexandr Evstigneev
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

package com.perl5.lang.perl.idea.intentions;

import com.perl5.PerlBundle;
import com.perl5.lang.perl.PerlLanguage;
import com.perl5.lang.perl.fileTypes.PerlFileTypePackage;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.preview.IntentionPreviewInfo;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.localize.LocalizeValue;
import consulo.perl5.intention.localize.PerlIntentionLocalize;
import consulo.project.Project;
import consulo.ui.InputBoxBuilder;
import consulo.ui.MessageBoxes;
import consulo.undoRedo.CommandProcessor;
import consulo.util.lang.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;

import java.util.List;


@ExtensionImpl
public class StringToHeredocIntention extends StringToLastHeredocIntention {
  @Override
  public String getId() {
    return "perl5.StringToHeredocIntention";
  }

  @Override
  public Language getLanguage() {
    return PerlLanguage.INSTANCE;
  }

  @Override
  public LocalizeValue[] getGroupPath() {
    return new LocalizeValue[0];
  }

  @Override
  public LocalizeValue getDescription() {
    return PerlIntentionLocalize.stringToHeredocDescription();
  }

  @Override
  public List<IntentionExample> getExamples() {
    return List.of(new IntentionExample(
      PerlFileTypePackage.INSTANCE,
      PerlIntentionLocalize.stringToHeredocBefore(),
      PerlIntentionLocalize.stringToHeredocAfter()
    ));
  }

  @Override
  @RequiredReadAction
  protected IntentionPreviewInfo generatePreview(IntentionContext previewContext) {
    PsiElement element = previewContext.findLeaf();
    if (element == null) {
      return IntentionPreviewInfo.EMPTY;
    }
    var oldMarker = ourMarker;
    try {
      ourMarker = "CUSTOM_MARKER";
      doInvoke(previewContext.project(), previewContext.editor(), element);
    }
    finally {
      ourMarker = oldMarker;
    }
    return IntentionPreviewInfo.DIFF;
  }

  @Override
  public boolean startInWriteAction() {
    return false;
  }

  @Override
  public @Nullable PsiElement getElementToMakeWritable(@NotNull PsiFile currentFile) {
    return currentFile;
  }

  @Override
  protected void applyFix(IntentionContext context, PsiElement element) {
    Project project = context.project();
    Editor editor = context.editor();
    // consulo: Messages are Swing dialogs (not available in web), the unified input box is asynchronous; the conversion
    // happens after the intention command is finished, so it runs in its own write command
    InputBoxBuilder.text()
      .title(LocalizeValue.of(PerlBundle.message("perl.intention.heredoc.dialog.title")))
      .text(LocalizeValue.of(PerlBundle.message("perl.intention.heredoc.dialog.prompt")))
      .asQuestion()
      .value(ourMarker)
      .showAsync(project)
      .whenComplete((markerText, error) -> {
        if (StringUtil.isEmpty(markerText)) {
          MessageBoxes.okError(LocalizeValue.of(PerlBundle.message("perl.intention.heredoc.error.message")))
            .title(LocalizeValue.of(PerlBundle.message("perl.intention.heredoc.error.title")))
            .showAsync(project);
          return;
        }
        if (!element.isValid()) {
          return;
        }
        ourMarker = markerText;
        CommandProcessor.getInstance().newCommand()
          .project(project)
          .name(getName())
          .inWriteAction()
          .run(() -> doInvoke(project, editor, element));
      });
  }

  @Override
  public LocalizeValue getName() {
    return PerlIntentionLocalize.stringToHeredocName();
  }

  @TestOnly
  public static void doWithMarker(@NotNull String marker, @NotNull Runnable runnable) {
    var currentMarker = ourMarker;
    // TODO consulo: no TestDialogManager/TestDialog in Consulo; upstream stubbed the input dialog to return `marker` and confirm dialogs with YES
    try {
      runnable.run();
    }
    finally {
      ourMarker = currentMarker;
    }
  }
}
