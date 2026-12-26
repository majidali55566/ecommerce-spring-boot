@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"catalog::api","identity::api"
                ,"common::exceptions","common :: storage-api"
                ,"store::api"}
)
package com.majid.ecommerce.vendor;