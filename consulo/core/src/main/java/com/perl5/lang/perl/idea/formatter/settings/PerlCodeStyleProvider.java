/*
 * Copyright 2013-2026 consulo.io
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
package com.perl5.lang.perl.idea.formatter.settings;

import com.perl5.lang.perl.PerlLanguage;
import com.perl5.lang.perl.fileTypes.PerlFileTypeScript;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.codeStyle.property.CodeStyleDescription;
import consulo.language.codeStyle.property.CodeStylePage;
import consulo.language.codeStyle.property.LanguageCodeStyleProvider;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.codeStyle.property.StandardCodeStylePages;
import consulo.language.codeStyle.property.StandardIndents;
import consulo.perl5.core.localize.PerlLocalize;

/**
 * @author VISTALL
 * @since 2026-12-28
 */
@ExtensionImpl
public class PerlCodeStyleProvider implements LanguageCodeStyleProvider {
    @Override
    public Language getLanguage() {
        return PerlLanguage.INSTANCE;
    }

    @Override
    public void describe(CodeStyleDescription description) {
        description.group(PerlCodeStyle.GROUP);
        description.defaults()
            .set(StandardCodeStyle.INDENT_SIZE, 4)
            .set(StandardCodeStyle.CONTINUATION_INDENT_SIZE, 4)
            .set(StandardCodeStyle.TAB_SIZE, 4);

        description.indents(StandardIndents.SMART);
        description.page(StandardCodeStylePages.INDENTS).sample(PerlLocalize.codestyleIndents(), PerlFileTypeScript.INSTANCE);

        describeSpaces(description.page(StandardCodeStylePages.SPACES));
        describeWrapping(description.page(StandardCodeStylePages.WRAPPING));

        description.page(PerlCodeStyle.PERL)
            .sample(PerlLocalize.codestylePerl5(), PerlFileTypeScript.INSTANCE)
            .add(
                PerlCodeStyle.OPTIONAL_QUOTES,
                PerlCodeStyle.OPTIONAL_QUOTES_HASH_INDEX,
                PerlCodeStyle.OPTIONAL_QUOTES_HEREDOC_OPENER,
                PerlCodeStyle.OPTIONAL_DEREFERENCE,
                PerlCodeStyle.OPTIONAL_DEREFERENCE_HASHREF_ELEMENT,
                PerlCodeStyle.OPTIONAL_DEREFERENCE_SIMPLE,
                PerlCodeStyle.OPTIONAL_PARENTHESES,
                PerlCodeStyle.OPTIONAL_TRAILING_COMMA,
                PerlCodeStyle.MAIN_FORMAT
            );
    }

    private static void describeSpaces(CodeStylePage page) {
        page.sample(PerlLocalize.codestyleSpaces(), PerlFileTypeScript.INSTANCE);

        // the formatter uses a standard option for a group of constructions, such an option has a title of its own
        page.section(StandardCodeStyle.SPACE_BEFORE_METHOD_PARENTHESES.getSection())
            .add(StandardCodeStyle.SPACE_BEFORE_METHOD_PARENTHESES, PerlLocalize.codeStyleOptionSpaceBeforeSignature())
            .add(StandardCodeStyle.SPACE_BEFORE_IF_PARENTHESES, PerlLocalize.codeStyleOptionCondition());
        page.add(
            StandardCodeStyle.SPACE_AROUND_ASSIGNMENT_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_LOGICAL_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_EQUALITY_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_RELATIONAL_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_BITWISE_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_ADDITIVE_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_MULTIPLICATIVE_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_SHIFT_OPERATORS,
            StandardCodeStyle.SPACE_AROUND_UNARY_OPERATOR,
            PerlCodeStyle.SPACE_AROUND_CONCAT_OPERATOR,
            PerlCodeStyle.SPACE_AROUND_RANGE_OPERATORS,
            PerlCodeStyle.SPACE_AROUND_DEREFERENCE
        );
        page.section(StandardCodeStyle.SPACE_BEFORE_IF_LBRACE.getSection())
            .add(StandardCodeStyle.SPACE_BEFORE_IF_LBRACE, PerlLocalize.codeStyleOptionSpaceBeforeCompoundBlock())
            .add(StandardCodeStyle.SPACE_BEFORE_DO_LBRACE, PerlLocalize.codeStyleOptionSpaceBeforeTermBlock());
        page.section(StandardCodeStyle.SPACE_BEFORE_ELSE_KEYWORD.getSection())
            .add(StandardCodeStyle.SPACE_BEFORE_ELSE_KEYWORD, PerlLocalize.codeStyleOptionSpaceBeforeElseKeyword());
        page.section(StandardCodeStyle.SPACE_WITHIN_BRACES.getSection())
            .add(StandardCodeStyle.SPACE_WITHIN_BRACES, PerlLocalize.codeStyleOptionSpaceWithinCodeBlock())
            .add(StandardCodeStyle.SPACE_WITHIN_PARENTHESES)
            .add(StandardCodeStyle.SPACE_WITHIN_METHOD_PARENTHESES, PerlLocalize.codeStyleOptionSpaceWithinSignature())
            .add(StandardCodeStyle.SPACE_WITHIN_EMPTY_METHOD_PARENTHESES, PerlLocalize.codeStyleOptionSpaceWithinEmptySignature())
            .add(StandardCodeStyle.SPACE_WITHIN_METHOD_CALL_PARENTHESES)
            .add(StandardCodeStyle.SPACE_WITHIN_IF_PARENTHESES, PerlLocalize.codeStyleOptionCondition())
            .add(StandardCodeStyle.SPACE_WITHIN_CAST_PARENTHESES, PerlLocalize.codeStyleOptionSpaceWithinBracedDereference());
        page.add(
            PerlCodeStyle.SPACES_WITHIN_ANON_HASH,
            PerlCodeStyle.SPACES_WITHIN_ANON_ARRAY,
            PerlCodeStyle.SPACE_WITHIN_QW_QUOTES,
            StandardCodeStyle.SPACE_BEFORE_QUEST,
            StandardCodeStyle.SPACE_AFTER_QUEST,
            StandardCodeStyle.SPACE_BEFORE_COLON,
            StandardCodeStyle.SPACE_AFTER_COLON,
            StandardCodeStyle.SPACE_BEFORE_COMMA,
            StandardCodeStyle.SPACE_AFTER_COMMA,
            StandardCodeStyle.SPACE_BEFORE_SEMICOLON,
            StandardCodeStyle.SPACE_AFTER_SEMICOLON,
            PerlCodeStyle.SPACE_BEFORE_ATTRIBUTE,
            PerlCodeStyle.SPACE_AFTER_HEREDOC_OPERATOR,
            PerlCodeStyle.SPACE_AFTER_VARIABLE_DECLARATION_KEYWORD
        );
    }

    private static void describeWrapping(CodeStylePage page) {
        page.sample(PerlLocalize.codestyleWrapping(), PerlFileTypeScript.INSTANCE)
            .sampleRightMargin(45)
            .add(
                StandardCodeStyle.WRAP_COMMENTS,
                PerlCodeStyle.ALIGN_COMMENTS_ON_CONSEQUENT_LINES,
                PerlCodeStyle.ALIGN_ANNOTATION_TYPE_SPECIFIERS,
                PerlCodeStyle.BRACE_STYLE_NAMESPACE,
                PerlCodeStyle.BRACE_STYLE_SUB,
                PerlCodeStyle.BRACE_STYLE_COMPOUND,
                PerlCodeStyle.ELSE_ON_NEW_LINE
            );

        page.section(PerlLocalize.codeStyleSectionSignature())
            .add(StandardCodeStyle.METHOD_PARAMETERS_WRAP, PerlLocalize.codeStyleSectionSignature())
            .add(StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS);
        page.add(
            PerlCodeStyle.VARIABLE_DECLARATION_WRAP,
            PerlCodeStyle.ALIGN_VARIABLE_DECLARATIONS,
            PerlCodeStyle.ATTRIBUTES_WRAP,
            PerlCodeStyle.ALIGN_ATTRIBUTES,
            StandardCodeStyle.CALL_PARAMETERS_WRAP,
            StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS_IN_CALLS,
            PerlCodeStyle.ALIGN_RIGHTWARD_CALLS
        );
        page.section(PerlLocalize.codeStyleSectionDereferenceChain())
            .add(StandardCodeStyle.METHOD_CALL_CHAIN_WRAP, PerlLocalize.codeStyleSectionDereferenceChain())
            .add(StandardCodeStyle.ALIGN_MULTILINE_CHAINED_METHODS)
            .add(PerlCodeStyle.METHOD_CALL_CHAIN_SIGN_NEXT_LINE);
        page.add(
            StandardCodeStyle.BINARY_OPERATION_WRAP,
            StandardCodeStyle.ALIGN_MULTILINE_BINARY_OPERATION,
            StandardCodeStyle.BINARY_OPERATION_SIGN_ON_NEXT_LINE
        );
        page.section(PerlLocalize.codeStyleSectionAssignment())
            .add(StandardCodeStyle.ASSIGNMENT_WRAP, PerlLocalize.codeStyleSectionAssignment())
            .add(StandardCodeStyle.PLACE_ASSIGNMENT_SIGN_ON_NEXT_LINE)
            .add(PerlCodeStyle.ALIGN_CONSECUTIVE_ASSIGNMENTS);
        page.add(
            StandardCodeStyle.TERNARY_OPERATION_WRAP,
            StandardCodeStyle.ALIGN_MULTILINE_TERNARY_OPERATION,
            StandardCodeStyle.TERNARY_OPERATION_SIGNS_ON_NEXT_LINE
        );
        page.section(PerlLocalize.codeStyleSectionList())
            .add(StandardCodeStyle.ARRAY_INITIALIZER_WRAP, PerlLocalize.codeStyleSectionList())
            .add(StandardCodeStyle.ALIGN_MULTILINE_ARRAY_INITIALIZER_EXPRESSION)
            .add(PerlCodeStyle.ALIGN_FAT_COMMA);
        page.add(
            PerlCodeStyle.QW_LIST_WRAP,
            PerlCodeStyle.ALIGN_QW_ELEMENTS
        );
    }
}
