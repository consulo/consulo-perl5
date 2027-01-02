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

package com.perl5.lang.perl.idea.intentions;

import com.perl5.lang.perl.PerlLanguage;
import com.perl5.lang.perl.fileTypes.PerlFileTypePackage;
import com.perl5.lang.perl.psi.PsiPerlExpr;
import com.perl5.lang.perl.psi.PsiPerlParenthesisedExpr;
import com.perl5.lang.perl.psi.PsiPerlStatementModifier;
import com.perl5.lang.perl.psi.impl.PerlFileImpl;
import com.perl5.lang.perl.psi.impl.PsiPerlStatementImpl;
import com.perl5.lang.perl.psi.utils.PerlElementFactory;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.document.util.TextRange;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiErrorElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.perl5.intention.localize.PerlIntentionLocalize;
import consulo.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// TODO consulo: upstream descriptionDirectoryName is intentionDescriptions/StatementToCompoundConverter, Consulo looks up intentionDescriptions/StatementToCompoundIntention
@ExtensionImpl
public class StatementToCompoundIntention extends ElementIntentionTool {
  @Override
  public String getId() {
    return "perl5.StatementToCompoundIntention";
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
    return PerlIntentionLocalize.statementToCompoundDescription();
  }

  @Override
  public List<IntentionExample> getExamples() {
    return List.of(new IntentionExample(
      PerlFileTypePackage.INSTANCE,
      PerlIntentionLocalize.statementToCompoundBefore(),
      PerlIntentionLocalize.statementToCompoundAfter()
    ));
  }

  @Override
  protected void applyFix(IntentionContext context, PsiElement element) {
    Project project = context.project();
    PsiPerlStatementImpl statement = getStatement(element);
    if (statement == null) {
      return;
    }
    PsiPerlStatementModifier modifier = statement.getModifier();
    if (modifier == null) {
      return;
    }
    PsiElement keyword = modifier.getFirstChild();
    if (keyword == null) {
      return;
    }

    PsiPerlExpr modifierExpression = PsiTreeUtil.getChildOfType(modifier, PsiPerlExpr.class);
    PsiPerlExpr valueExpression = modifierExpression instanceof PsiPerlParenthesisedExpr parenthesisedExpr ?
      parenthesisedExpr.getExpr() :
                                  modifierExpression;
    String conditionText = valueExpression == null ? "" : valueExpression.getText();

    TextRange modifierRangeInStatement = TextRange.from(modifier.getStartOffsetInParent(), modifier.getTextLength());
    String statementText = modifierRangeInStatement.replace(statement.getText(), "");

    String newCode = keyword.getText() +
                     "(" +
                     conditionText +
                     "){\n" +
                     statementText +
                     "\n}";

    PerlFileImpl fakeFile = PerlElementFactory.createFile(project, newCode);
    PsiElement[] children = fakeFile.getChildren();
    assert children.length == 1;
    statement.replace(children[0]);
  }

  @Override
  @RequiredReadAction
  protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
    return getStatement(element) != null ? getName() : null;
  }

  @Override
  public LocalizeValue getName() {
    return PerlIntentionLocalize.statementToCompoundName();
  }

  /**
   * @return statement with modifier under cursor, or null
   */
  private static @Nullable PsiPerlStatementImpl getStatement(@NotNull PsiElement elementAtCaret) {
    PsiPerlStatementImpl statement = PsiTreeUtil.getParentOfType(elementAtCaret, PsiPerlStatementImpl.class);
    if (PsiTreeUtil.findChildOfType(statement, PsiErrorElement.class) != null) {
      return null;
    }
    return statement != null && statement.getModifier() != null ? statement : null;
  }
}
