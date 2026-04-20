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
public final class UnblockAppUseCase_Factory implements Factory<UnblockAppUseCase> {
  private final Provider<DeviceRepository> repositoryProvider;

  public UnblockAppUseCase_Factory(Provider<DeviceRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public UnblockAppUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static UnblockAppUseCase_Factory create(Provider<DeviceRepository> repositoryProvider) {
    return new UnblockAppUseCase_Factory(repositoryProvider);
  }

  public static UnblockAppUseCase newInstance(DeviceRepository repository) {
    return new UnblockAppUseCase(repository);
  }
}
