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
public final class GetManagedAppsUseCase_Factory implements Factory<GetManagedAppsUseCase> {
  private final Provider<DeviceRepository> repositoryProvider;

  public GetManagedAppsUseCase_Factory(Provider<DeviceRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetManagedAppsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetManagedAppsUseCase_Factory create(
      Provider<DeviceRepository> repositoryProvider) {
    return new GetManagedAppsUseCase_Factory(repositoryProvider);
  }

  public static GetManagedAppsUseCase newInstance(DeviceRepository repository) {
    return new GetManagedAppsUseCase(repository);
  }
}
