package com.ElOuedUniv.maktaba.data.di

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {
    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = "https://njrbbizxzzrsqzmaaxge.supabase.co",
            supabaseKey = "sb_publishable_jHVzFdtC8n2NddToRPVCRQ_F-p-Us5z"
        ) {
            install(Postgrest)
            install(Storage)
        }
    }
}
