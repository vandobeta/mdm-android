package com.mdm.android.ui.screens.settings;

import com.mdm.android.domain.usecase.RefreshDeviceStatusUseCase;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<RefreshDeviceStatusUseCase> refreshDeviceStatusUseCaseProvider;

  public SettingsViewModel_Factory(
      Provider<RefreshDeviceStatusUseCase> refreshDeviceStatusUseCaseProvider) {
    this.refreshDeviceStatusUseCaseProvider = refreshDeviceStatusUseCaseProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(refreshDeviceStatusUseCaseProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<RefreshDeviceStatusUseCase> refreshDeviceStatusUseCaseProvider) {
    return new SettingsViewModel_Factory(refreshDeviceStatusUseCaseProvider);
  }

  public static SettingsViewModel newInstance(
      RefreshDeviceStatusUseCase refreshDeviceStatusUseCase) {
    return new SettingsViewModel(refreshDeviceStatusUseCase);
  }
}
