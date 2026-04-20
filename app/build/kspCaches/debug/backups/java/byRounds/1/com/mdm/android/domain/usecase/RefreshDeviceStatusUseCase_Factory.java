package com.mdm.android.domain.usecase;

import com.mdm.android.data.repository.DeviceRepository;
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
public final class RefreshDeviceStatusUseCase_Factory implements Factory<RefreshDeviceStatusUseCase> {
  private final Provider<DeviceRepository> repositoryProvider;

  public RefreshDeviceStatusUseCase_Factory(Provider<DeviceRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RefreshDeviceStatusUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static RefreshDeviceStatusUseCase_Factory create(
      Provider<DeviceRepository> repositoryProvider) {
    return new RefreshDeviceStatusUseCase_Factory(repositoryProvider);
  }

  public static RefreshDeviceStatusUseCase newInstance(DeviceRepository repository) {
    return new RefreshDeviceStatusUseCase(repository);
  }
}
