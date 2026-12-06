val catalogs: VersionCatalogsExtension = extensions.getByType(VersionCatalogsExtension::class.java)
println("Catalogs: ${catalogs.catalogNames.sorted()}")
catalogs.find("hubdle").ifPresent { hubdle: VersionCatalog ->
    println("adarshr-test-logger: ${hubdle.findVersion("adarshr-test-logger").get().requiredVersion}")
    println("android: ${hubdle.findVersion("android").get().strictVersion}")
}
