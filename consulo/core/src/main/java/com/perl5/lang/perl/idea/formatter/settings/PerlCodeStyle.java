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
import com.perl5.lang.perl.util.PerlPackageUtilCore;
import consulo.language.codeStyle.BraceStyle;
import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.WrapType;
import consulo.language.codeStyle.localize.CodeStyleLocalize;
import consulo.language.codeStyle.property.CodeStyleChoice;
import consulo.language.codeStyle.property.CodeStyleChoices;
import consulo.language.codeStyle.property.CodeStylePageType;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStylePropertyGroup;
import consulo.language.codeStyle.property.CodeStyleValues;
import consulo.localize.LocalizeValue;
import consulo.perl5.core.localize.PerlLocalize;

import java.util.List;

/**
 * The options of the code style only Perl has.
 *
 * @author VISTALL
 * @since 2026-12-28
 */
public final class PerlCodeStyle {
    public static final CodeStylePropertyGroup GROUP = CodeStylePropertyGroup.create("Perl5CodeStyleSettings");

    public static final CodeStylePageType PERL = new CodeStylePageType("perl5", PerlLocalize.codeStylePagePerl());

    private static final List<CodeStyleChoice<PerlOptionalConstruction>> OPTIONAL = optional(
        "force",
        PerlLocalize.codeStyleChoiceForce(),
        "suppress",
        PerlLocalize.codeStyleChoiceSuppress()
    );

    // the titles of the next three are Perl code, there is nothing to translate

    private static final List<CodeStyleChoice<PerlOptionalConstruction>> HASHREF_ELEMENT = optional(
        "short",
        LocalizeValue.of("$$hashref{key}"),
        "arrow",
        LocalizeValue.of("$hashref->{key}")
    );

    private static final List<CodeStyleChoice<PerlOptionalConstruction>> SIMPLE_DEREFERENCE = optional(
        "braced",
        LocalizeValue.of("@{$reference}"),
        "unbraced",
        LocalizeValue.of("@$reference")
    );

    private static final List<CodeStyleChoice<PerlOptionalConstruction>> MAIN_PACKAGE = optional(
        "main",
        LocalizeValue.of(PerlPackageUtilCore.MAIN_NAMESPACE_FULL),
        "empty",
        LocalizeValue.of(PerlPackageUtilCore.MAIN_NAMESPACE_SHORT)
    );

    private static final List<CodeStyleChoice<PerlAssignmentAlignment>> ASSIGNMENT_ALIGNMENTS = List.of(
        new CodeStyleChoice<>(
            PerlAssignmentAlignment.NONE,
            "do_not_align",
            PerlLocalize.codeStyleChoiceAlignAssignmentsNone(),
            List.of("0")
        ),
        new CodeStyleChoice<>(
            PerlAssignmentAlignment.IN_STATEMENT,
            "in_statement",
            PerlLocalize.codeStyleChoiceAlignAssignmentsStatement(),
            List.of("1")
        ),
        new CodeStyleChoice<>(
            PerlAssignmentAlignment.ON_CONSECUTIVE_LINES,
            "on_consecutive_lines",
            PerlLocalize.codeStyleChoiceAlignAssignmentsLines(),
            List.of("2")
        )
    );

    // the numbers older versions have saved are not the ones of the standard brace styles
    private static final List<CodeStyleChoice<BraceStyle>> BRACE_PLACEMENTS = List.of(
        new CodeStyleChoice<>(
            BraceStyle.EndOfLine,
            "end_of_line",
            CodeStyleLocalize.wrappingBracePlacementEndOfLine(),
            List.of("0")
        ),
        new CodeStyleChoice<>(
            BraceStyle.NextLine,
            "next_line",
            CodeStyleLocalize.wrappingBracePlacementNextLine(),
            List.of("1")
        )
    );

    // spaces

    public static final CodeStyleProperty<Boolean> SPACE_AROUND_CONCAT_OPERATOR = GROUP.bool("SPACE_AROUND_CONCAT_OPERATOR")
        .title(PerlLocalize.codeStyleOptionSpaceAroundConcatOperator())
        .section(CodeStyleLocalize.groupSpacesAroundOperators())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AROUND_RANGE_OPERATORS = GROUP.bool("SPACE_AROUND_RANGE_OPERATORS")
        .title(PerlLocalize.codeStyleOptionSpaceAroundRangeOperators())
        .section(CodeStyleLocalize.groupSpacesAroundOperators())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AROUND_DEREFERENCE = GROUP.bool("SPACE_AROUND_DEREFERENCE")
        .title(PerlLocalize.codeStyleOptionSpaceAroundDereference())
        .section(CodeStyleLocalize.groupSpacesAroundOperators())
        .build();

    public static final CodeStyleProperty<Boolean> SPACES_WITHIN_ANON_HASH = GROUP.bool("SPACES_WITHIN_ANON_HASH")
        .title(PerlLocalize.codeStyleOptionSpacesWithinAnonHash())
        .section(CodeStyleLocalize.groupSpacesWithin())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACES_WITHIN_ANON_ARRAY = GROUP.bool("SPACES_WITHIN_ANON_ARRAY")
        .title(PerlLocalize.codeStyleOptionSpacesWithinAnonArray())
        .section(CodeStyleLocalize.groupSpacesWithin())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_WITHIN_QW_QUOTES = GROUP.bool("SPACE_WITHIN_QW_QUOTES")
        .title(PerlLocalize.codeStyleOptionQwList())
        .section(CodeStyleLocalize.groupSpacesWithin())
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_ATTRIBUTE = GROUP.bool("SPACE_BEFORE_ATTRIBUTE")
        .title(PerlLocalize.codeStyleOptionSpaceBeforeAttribute())
        .section(CodeStyleLocalize.groupSpacesOther())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AFTER_HEREDOC_OPERATOR = GROUP.bool("SPACE_AFTER_HEREDOC_OPERATOR")
        .title(PerlLocalize.codeStyleOptionSpaceAfterHeredocOperator())
        .section(CodeStyleLocalize.groupSpacesOther())
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AFTER_VARIABLE_DECLARATION_KEYWORD =
        GROUP.bool("SPACE_AFTER_VARIABLE_DECLARATION_KEYWORD")
            .title(PerlLocalize.codeStyleOptionSpaceAfterVariableDeclarationKeyword())
            .section(CodeStyleLocalize.groupSpacesOther())
            .defaultValue(true)
            .build();

    // wrapping, braces and alignment

    public static final CodeStyleProperty<BraceStyle> BRACE_STYLE_NAMESPACE = GROUP.choice("BRACE_STYLE_NAMESPACE", BRACE_PLACEMENTS)
        .title(PerlLocalize.codeStyleOptionBraceStyleNamespace())
        .section(CodeStyleLocalize.wrappingBracePlacement())
        .build();

    public static final CodeStyleProperty<BraceStyle> BRACE_STYLE_SUB = GROUP.choice("BRACE_STYLE_SUB", BRACE_PLACEMENTS)
        .title(PerlLocalize.codeStyleOptionBraceStyleSub())
        .section(CodeStyleLocalize.wrappingBracePlacement())
        .build();

    public static final CodeStyleProperty<BraceStyle> BRACE_STYLE_COMPOUND = GROUP.choice("BRACE_STYLE_COMPOUND", BRACE_PLACEMENTS)
        .title(PerlLocalize.codeStyleSectionCompound())
        .section(CodeStyleLocalize.wrappingBracePlacement())
        .build();

    public static final CodeStyleProperty<Boolean> ELSE_ON_NEW_LINE = GROUP.bool("ELSE_ON_NEW_LINE")
        .title(PerlLocalize.codeStyleOptionElseOnNewLine())
        .section(PerlLocalize.codeStyleSectionCompound())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<PerlAssignmentAlignment> ALIGN_CONSECUTIVE_ASSIGNMENTS =
        GROUP.choice("ALIGN_CONSECUTIVE_ASSIGNMENTS", ASSIGNMENT_ALIGNMENTS)
            .title(PerlLocalize.codeStyleOptionAlignConsecutiveAssignments())
            .section(PerlLocalize.codeStyleSectionAssignment())
            .build();

    public static final CodeStyleProperty<Boolean> METHOD_CALL_CHAIN_SIGN_NEXT_LINE = GROUP.bool("METHOD_CALL_CHAIN_SIGN_NEXT_LINE")
        .title(PerlLocalize.codeStyleOptionMethodCallChainSignNextLine())
        .section(PerlLocalize.codeStyleSectionDereferenceChain())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> ALIGN_RIGHTWARD_CALLS = GROUP.bool("ALIGN_RIGHTWARD_CALLS")
        .title(PerlLocalize.codeStyleOptionAlignRightwardCalls())
        .section(CodeStyleLocalize.wrappingMethodArguments())
        .build();

    public static final CodeStyleProperty<WrapType> VARIABLE_DECLARATION_WRAP =
        GROUP.choice("VARIABLE_DECLARATION_WRAP", CodeStyleChoices.WRAP)
            .title(PerlLocalize.codeStyleSectionVariableDeclarations())
            .section(PerlLocalize.codeStyleSectionVariableDeclarations())
            .build();

    public static final CodeStyleProperty<Boolean> ALIGN_VARIABLE_DECLARATIONS = GROUP.bool("ALIGN_VARIABLE_DECLARATIONS")
        .title(CodeStyleLocalize.wrappingAlignWhenMultiline())
        .section(PerlLocalize.codeStyleSectionVariableDeclarations())
        .build();

    public static final CodeStyleProperty<WrapType> ATTRIBUTES_WRAP = GROUP.choice("ATTRIBUTES_WRAP", CodeStyleChoices.WRAP)
        .title(PerlLocalize.codeStyleSectionAttributes())
        .section(PerlLocalize.codeStyleSectionAttributes())
        .build();

    public static final CodeStyleProperty<Boolean> ALIGN_ATTRIBUTES = GROUP.bool("ALIGN_ATTRIBUTES")
        .title(CodeStyleLocalize.wrappingAlignWhenMultiline())
        .section(PerlLocalize.codeStyleSectionAttributes())
        .build();

    public static final CodeStyleProperty<Boolean> ALIGN_FAT_COMMA = GROUP.bool("ALIGN_FAT_COMMA")
        .title(PerlLocalize.codeStyleOptionAlignFatComma())
        .section(PerlLocalize.codeStyleSectionList())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<WrapType> QW_LIST_WRAP = GROUP.choice("QW_LIST_WRAP", CodeStyleChoices.WRAP)
        .title(PerlLocalize.codeStyleOptionQwList())
        .section(PerlLocalize.codeStyleOptionQwList())
        .build();

    public static final CodeStyleProperty<Boolean> ALIGN_QW_ELEMENTS = GROUP.bool("ALIGN_QW_ELEMENTS")
        .title(PerlLocalize.codeStyleOptionAlignQwElements())
        .section(PerlLocalize.codeStyleOptionQwList())
        .build();

    public static final CodeStyleProperty<Boolean> ALIGN_COMMENTS_ON_CONSEQUENT_LINES = GROUP.bool("ALIGN_COMMENTS_ON_CONSEQUENT_LINES")
        .title(PerlLocalize.codeStyleOptionAlignCommentsOnConsequentLines())
        .section(CodeStyleLocalize.wrappingComments())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> ALIGN_ANNOTATION_TYPE_SPECIFIERS = GROUP.bool("ALIGN_ANNOTATION_TYPE_SPECIFIERS")
        .title(PerlLocalize.codeStyleOptionAlignAnnotationTypeSpecifiers())
        .section(PerlLocalize.codeStyleSectionAnnotations())
        .defaultValue(true)
        .build();

    // optional constructions

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_QUOTES = GROUP.choice("OPTIONAL_QUOTES", OPTIONAL)
        .title(PerlLocalize.codeStyleOptionOptionalQuotes())
        .section(PerlLocalize.codeStyleSectionOptionalQuotes())
        .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_QUOTES_HASH_INDEX =
        GROUP.choice("OPTIONAL_QUOTES_HASH_INDEX", OPTIONAL)
            .title(PerlLocalize.codeStyleOptionOptionalQuotesHashIndex())
            .section(PerlLocalize.codeStyleSectionOptionalQuotes())
            .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_QUOTES_HEREDOC_OPENER =
        GROUP.choice("OPTIONAL_QUOTES_HEREDOC_OPENER", OPTIONAL)
            .title(PerlLocalize.codeStyleOptionOptionalQuotesHeredocOpener())
            .section(PerlLocalize.codeStyleSectionOptionalQuotes())
            .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_DEREFERENCE = GROUP.choice("OPTIONAL_DEREFERENCE", OPTIONAL)
        .title(PerlLocalize.codeStyleOptionOptionalDereference())
        .section(PerlLocalize.codeStyleSectionDereferencing())
        .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_DEREFERENCE_HASHREF_ELEMENT =
        GROUP.choice("OPTIONAL_DEREFERENCE_HASHREF_ELEMENT", HASHREF_ELEMENT)
            .title(PerlLocalize.codeStyleOptionOptionalDereferenceHashrefElement())
            .section(PerlLocalize.codeStyleSectionDereferencing())
            .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_DEREFERENCE_SIMPLE =
        GROUP.choice("OPTIONAL_DEREFERENCE_SIMPLE", SIMPLE_DEREFERENCE)
            .title(PerlLocalize.codeStyleOptionOptionalDereferenceSimple())
            .section(PerlLocalize.codeStyleSectionDereferencing())
            .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_PARENTHESES = GROUP.choice("OPTIONAL_PARENTHESES", OPTIONAL)
        .title(PerlLocalize.codeStyleOptionOptionalParentheses())
        .section(PerlLocalize.codeStyleSectionOptionalParentheses())
        .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> OPTIONAL_TRAILING_COMMA =
        GROUP.choice("OPTIONAL_TRAILING_COMMA", OPTIONAL)
            .title(PerlLocalize.codeStyleOptionOptionalTrailingComma())
            .section(PerlLocalize.codeStyleSectionOptionalComma())
            .build();

    public static final CodeStyleProperty<PerlOptionalConstruction> MAIN_FORMAT = GROUP.choice("MAIN_FORMAT", MAIN_PACKAGE)
        .title(PerlLocalize.codeStyleOptionMainFormat())
        .section(CodeStyleLocalize.groupSpacesOther())
        .build();

    private PerlCodeStyle() {
    }

    public static CodeStyleValues of(CodeStyleSettings settings) {
        return settings.getValues(PerlLanguage.INSTANCE);
    }

    private static List<CodeStyleChoice<PerlOptionalConstruction>> optional(
        String forceText,
        LocalizeValue forceTitle,
        String suppressText,
        LocalizeValue suppressTitle
    ) {
        return List.of(
            new CodeStyleChoice<>(PerlOptionalConstruction.WHATEVER, "as_is", PerlLocalize.codeStyleChoiceAsIs(), List.of("0")),
            new CodeStyleChoice<>(PerlOptionalConstruction.FORCE, forceText, forceTitle, List.of("1")),
            new CodeStyleChoice<>(PerlOptionalConstruction.SUPPRESS, suppressText, suppressTitle, List.of("2"))
        );
    }
}
