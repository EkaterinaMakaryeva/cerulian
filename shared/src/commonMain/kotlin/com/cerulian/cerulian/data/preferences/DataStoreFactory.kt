package com.cerulian.cerulian.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

/**
 * Expect/Actual pattern for platform-specific DataStore creation
 */
expect fun createDataStore(): DataStore<Preferences>
