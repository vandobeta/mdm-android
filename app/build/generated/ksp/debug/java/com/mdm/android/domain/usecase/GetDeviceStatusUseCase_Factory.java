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
public final class GetDeviceStatusUseCase_Factory implements Factory<GetDeviceStatusUseCase> {
  private final Provider<DeviceRepository> repositoryProvider;

  public GetDeviceStatusUseCase_Factory(Provider<DeviceRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetDeviceStatusUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetDeviceStatusUseCase_Factory create(
      Provider<DeviceRepository> repositoryProvider) {
    return new GetDeviceStatusUseCase_Factory(repositoryProvider);
  }

  public static GetDeviceStatusUseCase newInstance(DeviceRepository repository) {
    return new GetDeviceStatusUseCase(repository);
  }
}
