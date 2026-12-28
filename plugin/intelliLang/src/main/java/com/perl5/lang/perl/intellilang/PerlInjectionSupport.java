/*
 * Copyright 2015-2022 Alexandr Evstigneev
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

package com.perl5.lang.perl.intellilang;

import consulo.annotation.component.ExtensionImpl;
import consulo.language.psi.PsiLanguageInjectionHost;
import com.perl5.PerlIcons;
import com.perl5.lang.perl.psi.PerlCompositeElement;
import com.perl5.lang.perl.psi.utils.PerlAnnotations;
import consulo.language.inject.advanced.AbstractLanguageInjectionSupport;
import consulo.language.inject.advanced.InjectionTemplate;
import consulo.localize.LocalizeValue;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@ExtensionImpl
public class PerlInjectionSupport extends AbstractLanguageInjectionSupport {
  private static final Class<?>[] PATTERNS_CLASSES = new Class[]{PerlInjectionPatterns.class};

  @Override
  public @NotNull String getId() {
    return "perl5";
  }

  @Override
  public boolean isApplicableTo(PsiLanguageInjectionHost host) {
    return host instanceof PerlCompositeElement && !PerlAnnotations.isInjectionSuppressed(host);
  }

  @Override
  public boolean useDefaultInjector(PsiLanguageInjectionHost host) {
    return true;
  }

  @Override
  public @NotNull Class<?> @NotNull [] getPatternClasses() {
    return PATTERNS_CLASSES;
  }

  @Override
  public List<InjectionTemplate> getTemplates() {
    InjectionTemplate template = createGenericTemplate(PerlIcons.PERL_LANGUAGE_ICON);
    LocalizeValue name = LocalizeValue.localizeTODO(PerlIntelliLangBundle.message("settings.action.text"));
    return List.of(new InjectionTemplate(name, template.icon(), template.factory()));
  }
}
