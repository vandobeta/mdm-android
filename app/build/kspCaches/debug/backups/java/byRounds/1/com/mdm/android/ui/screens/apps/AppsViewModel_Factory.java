package com.mdm.android.ui.screens.apps;

import com.mdm.android.domain.usecase.BlockAppUseCase;
import com.mdm.android.domain.usecase.GetManagedAppsUseCase;
import com.mdm.android.domain.usecase.UnblockAppUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class AppsViewModel_Factory implements Factory<AppsViewModel> {
  private final Provider<GetManagedAppsUseCase> getManagedAppsUseCaseProvider;

  private final Provider<BlockAppUseCase> blockAppUseCaseProvider;

  private final Provider<UnblockAppUseCase> unblockAppUseCaseProvider;

  public AppsViewModel_Factory(Provider<GetManagedAppsUseCase> getManagedAppsUseCaseProvider,
      Provider<BlockAppUseCase> blockAppUseCaseProvider,
      Provider<UnblockAppUseCase> unblockAppUseCaseProvider) {
    this.getManagedAppsUseCaseProvider = getManagedAppsUseCaseProvider;
    this.blockAppUseCaseProvider = blockAppUseCaseProvider;
    this.unblockAppUseCaseProvider = unblockAppUseCaseProvider;
  }

  @Override
  public AppsViewModel get() {
    return newInstance(getManagedAppsUseCaseProvider.get(), blockAppUseCaseProvider.get(), unblockAppUseCaseProvider.get());
  }

  public static AppsViewModel_Factory create(
      Provider<GetManagedAppsUseCase> getManagedAppsUseCaseProvider,
      Provider<BlockAppUseCase> blockAppUseCaseProvider,
      Provider<UnblockAppUseCase> unblockAppUseCaseProvider) {
    return new AppsViewModel_Factory(getManagedAppsUseCaseProvider, blockAppUseCaseProvider, unblockAppUseCaseProvider);
  }

  public static AppsViewModel newInstance(GetManagedAppsUseCase getManagedAppsUseCase,
      BlockAppUseCase blockAppUseCase, UnblockAppUseCase unblockAppUseCase) {
    return new AppsViewModel(getManagedAppsUseCase, blockAppUseCase, unblockAppUseCase);
  }
}
