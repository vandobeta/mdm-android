package com.mdm.android.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class DeviceRepositoryImpl_Factory implements Factory<DeviceRepositoryImpl> {
  @Override
  public DeviceRepositoryImpl get() {
    return newInstance();
  }

  public static DeviceRepositoryImpl_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DeviceRepositoryImpl newInstance() {
    return new DeviceRepositoryImpl();
  }

  private static final class InstanceHolder {
    private static final DeviceRepositoryImpl_Factory INSTANCE = new DeviceRepositoryImpl_Factory();
  }
}
