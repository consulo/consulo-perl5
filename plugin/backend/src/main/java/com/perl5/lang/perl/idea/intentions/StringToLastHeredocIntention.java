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

import com.perl5.lang.perl.PerlLanguage;
import com.perl5.lang.perl.fileTypes.PerlFileTypePackage;
import com.perl5.lang.perl.psi.*;
import com.perl5.lang.perl.psi.utils.PerlElementFactory;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.document.Document;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.ElementManipulators;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.localize.LocalizeValue;
import consulo.perl5.intention.localize.PerlIntentionLocalize;
import consulo.project.Project;
import consulo.util.lang.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.List;


@ExtensionImpl
public class StringToLastHeredocIntention extends ElementIntentionTool {
  @Override
  public String getId() {
    return "perl5.StringToLastHeredocIntention";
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
    return PerlIntentionLocalize.stringToLastHeredocDescription();
  }

  @Override
  public List<IntentionExample> getExamples() {
    return List.of(new IntentionExample(
      PerlFileTypePackage.INSTANCE,
      PerlIntentionLocalize.stringToLastHeredocBefore(),
      PerlIntentionLocalize.stringToLastHeredocAfter()
    ));
  }

  protected static @NotNull String ourMarker = "HEREDOC";

  @Override
  protected void applyFix(IntentionContext context, PsiElement element) {
    Project project = context.project();
    Editor editor = context.editor();
    doInvoke(project, editor, element);
  }

  protected static void doInvoke(@NotNull Project project, Editor editor, @NotNull PsiElement element) {
    PsiElement stringElement = element.getParent();
    assert stringElement instanceof PerlString;
    char quoteSymbol = '"';
    if (stringElement instanceof PsiPerlStringSq) {
      quoteSymbol = '\'';
    }
    else if (stringElement instanceof PsiPerlStringXq) {
      quoteSymbol = '`';
    }

    String contentText = ElementManipulators.getValueText(stringElement);
    String heredocString =
      contentText +
      "\n" +
      ourMarker +
      "\n";

    List<PsiElement> heredocElements = PerlElementFactory.createHereDocElements(project, quoteSymbol, ourMarker, "");

    PsiFile currentFile = stringElement.getContainingFile();
    int newLineIndex = StringUtil.indexOf(currentFile.getNode().getChars(), "\n", stringElement.getTextRange().getEndOffset());
    if (newLineIndex > 1) {
      PsiElement anchor = currentFile.findElementAt(newLineIndex);
      // fixme we should check here if \n in unbreakable entity - regex, qw, string, something else...
      if (anchor != null && (anchor.getParent() instanceof PerlString || anchor.getParent() instanceof PsiPerlStringList)) {
        return;
      }
    }
    else if (newLineIndex < 0) {
      heredocString = "\n" + heredocString;
      newLineIndex = currentFile.getTextLength() - 1;
    }

    final Document document = editor.getDocument();
    newLineIndex -= stringElement.getTextLength();
    PsiElement heredocOpener = heredocElements.getFirst();
    newLineIndex += heredocOpener.getTextLength();
    stringElement.replace(heredocOpener); // replace string with heredoc opener
    var psiDocumentManager = PsiDocumentManager.getInstance(element.getProject());
    psiDocumentManager.doPostponedOperationsAndUnblockDocument(document);

    psiDocumentManager.doPostponedOperationsAndUnblockDocument(document);
    document.insertString(newLineIndex + 1, heredocString);
    psiDocumentManager.commitDocument(document);
  }

  @Override
  @RequiredReadAction
  protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
    PsiElement parent = element.getParent();
    PsiElement grandParent = parent == null ? null : parent.getParent();
    return !(grandParent instanceof PerlHeredocOpener) &&
           (parent instanceof PsiPerlStringDq || parent instanceof PsiPerlStringSq || parent instanceof PsiPerlStringXq) ? getName() : null;
  }

  @Override
  public LocalizeValue getName() {
    return PerlIntentionLocalize.stringToLastHeredocName(ourMarker);
  }
}
