

@ApplicationModule(allowedDependencies = {
        "common :: storage-api",
        "common :: exceptions",
        "common :: entity",
        "identity :: api",
        "store :: api"
})

package com.majid.ecommerce.catalog;
import org.springframework.modulith.ApplicationModule;

