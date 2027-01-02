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
import com.perl5.lang.perl.psi.*;
import com.perl5.lang.perl.psi.utils.PerlElementFactory;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiWhiteSpace;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.perl5.intention.localize.PerlIntentionLocalize;
import consulo.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;


// TODO consulo: upstream descriptionDirectoryName is intentionDescriptions/ForeachToForConverter, Consulo looks up intentionDescriptions/ForeachToForIntention
@ExtensionImpl
public class ForeachToForIntention extends ElementIntentionTool {
  @Override
  public String getId() {
    return "perl5.ForeachToForIntention";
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
    return PerlIntentionLocalize.foreachToForDescription();
  }

  @Override
  public List<IntentionExample> getExamples() {
    return List.of(new IntentionExample(
      PerlFileTypePackage.INSTANCE,
      PerlIntentionLocalize.foreachToForBefore(),
      PerlIntentionLocalize.foreachToForAfter()
    ));
  }

  @Override
  public LocalizeValue getName() {
    return PerlIntentionLocalize.foreachToForName();
  }

  private @Nullable PerlForeachCompound getForeachStatement(@NotNull PsiElement element) {
    PerlForeachCompound forCompound = PsiTreeUtil.getParentOfType(element, PerlForeachCompound.class);
    if (forCompound == null) {
      return null;
    }

    // fixme we should work without variable and without declaration
    PsiPerlForeachIterator foreachIterator = forCompound.getForeachIterator();
    return foreachIterator != null &&
           foreachIterator.getExpr() instanceof PsiPerlVariableDeclarationLexical ? forCompound : null;
  }

  @Override
  @RequiredReadAction
  protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
    PerlForeachCompound foreachStatement = getForeachStatement(element);
    if (foreachStatement == null) {
      return null;
    }
    PsiPerlForeachIterator foreachIterator = foreachStatement.getForeachIterator();
    if( foreachIterator == null){
      return null;
    }

    PsiPerlExpr iterableList = foreachStatement.getConditionExpr();
    if( iterableList == null){
      return null;
    }

    return foreachStatement.getBlock() != null ? getName() : null;
  }

  @Override
  protected void applyFix(IntentionContext context, PsiElement element) {
    Project project = context.project();
    PerlForeachCompound foreachStatement = Objects.requireNonNull(getForeachStatement(element));
    PsiPerlForeachIterator foreachIterator = Objects.requireNonNull(foreachStatement.getForeachIterator());
    PsiPerlExpr variableDeclaration = Objects.requireNonNull(foreachIterator.getExpr());
    PsiPerlExpr iterableList = Objects.requireNonNull(foreachStatement.getConditionExpr());
    PsiPerlBlock block = Objects.requireNonNull(foreachStatement.getBlock());

    PsiPerlForCompound indexedFor = createIndexedFor(project, (PsiPerlVariableDeclarationLexical)variableDeclaration, iterableList, block);
    foreachStatement.replace(indexedFor);
  }

  public static PsiPerlForCompound createIndexedFor(@NotNull Project project,
                                                    @NotNull PsiPerlVariableDeclarationLexical variableDeclaration,
                                                    @NotNull PsiPerlExpr iterableExpr,
                                                    @NotNull PsiPerlBlock forBlock) {
    // check if listExpr is a single array or a list expression
    // fixme how about cast?
    PsiElement[] children = iterableExpr.getChildren();
    boolean isSingleArray = children.length == 1 && children[0] instanceof PsiPerlArrayVariable;

    String arrayName;
    if (isSingleArray) {
      PsiPerlArrayVariable childArray = (PsiPerlArrayVariable)children[0];
      arrayName = childArray.getName();
    }
    else {
      arrayName = "list";
    }

    // Assign iterationVariable = iterationArray[$idx]
    String assignStatementStr = String.format("%s = $%s[$idx];",
                                              variableDeclaration.getText(),
                                              arrayName);
    PsiPerlStatement assignStatement = createPsiOfTypeFromSyntax(project, assignStatementStr, PsiPerlStatement.class);

    // Define where to insert the new statement
    PsiPerlStatement[] statementList = PsiTreeUtil.getChildrenOfType(forBlock, PsiPerlStatement.class);
    PsiElement anchorPoint = statementList == null ? forBlock.getLastChild() : statementList[0];
    forBlock.addBefore(assignStatement, anchorPoint);

    String indexedForSyntax = String.format("for (my $idx = 0; $idx < scalar(@%s); $idx++) %s",
                                            arrayName,
                                            forBlock.getText());

    PsiPerlForCompound result = createPsiOfTypeFromSyntax(project, indexedForSyntax, PsiPerlForCompound.class);

    if (!isSingleArray) {
      // declare and initialize the new array before the new for
      String newListSyntax = String.format("my @%s = %s;\n", arrayName, iterableExpr.getText());
      PsiPerlStatement newListStatement = createPsiOfTypeFromSyntax(project, newListSyntax, PsiPerlStatement.class);
      PsiWhiteSpace newLineElement = createPsiOfTypeFromSyntax(project, newListSyntax, PsiWhiteSpace.class);
      result.addBefore(newLineElement, result.getFirstChild());
      result.addBefore(newListStatement, result.getFirstChild());
    }

    assert result != null : "While creating PsiPerlForCompound";
    return result;
  }

  private static <T extends PsiElement> T createPsiOfTypeFromSyntax(Project project, String syntax, Class<T> type) {
    return PsiTreeUtil.findChildOfType(PerlElementFactory.createFile(project, syntax), type);
  }
}
