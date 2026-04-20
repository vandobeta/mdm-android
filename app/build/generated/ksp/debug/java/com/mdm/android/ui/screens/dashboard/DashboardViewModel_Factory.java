package com.mdm.android.ui.screens.dashboard;

import com.mdm.android.domain.usecase.GetDeviceStatusUseCase;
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
public final class DashboardViewModel_Factory implements Factory<DashboardViewModel> {
  private final Provider<GetDeviceStatusUseCase> getDeviceStatusUseCaseProvider;

  private final Provider<RefreshDeviceStatusUseCase> refreshDeviceStatusUseCaseProvider;

  public DashboardViewModel_Factory(Provider<GetDeviceStatusUseCase> getDeviceStatusUseCaseProvider,
      Provider<RefreshDeviceStatusUseCase> refreshDeviceStatusUseCaseProvider) {
    this.getDeviceStatusUseCaseProvider = getDeviceStatusUseCaseProvider;
    this.refreshDeviceStatusUseCaseProvider = refreshDeviceStatusUseCaseProvider;
  }

  @Override
  public DashboardViewModel get() {
    return newInstance(getDeviceStatusUseCaseProvider.get(), refreshDeviceStatusUseCaseProvider.get());
  }

  public static DashboardViewModel_Factory create(
      Provider<GetDeviceStatusUseCase> getDeviceStatusUseCaseProvider,
      Provider<RefreshDeviceStatusUseCase> refreshDeviceStatusUseCaseProvider) {
    return new DashboardViewModel_Factory(getDeviceStatusUseCaseProvider, refreshDeviceStatusUseCaseProvider);
  }

  public static DashboardViewModel newInstance(GetDeviceStatusUseCase getDeviceStatusUseCase,
      RefreshDeviceStatusUseCase refreshDeviceStatusUseCase) {
    return new DashboardViewModel(getDeviceStatusUseCase, refreshDeviceStatusUseCase);
  }
}
