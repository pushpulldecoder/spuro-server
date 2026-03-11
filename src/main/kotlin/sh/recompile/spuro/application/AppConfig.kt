package sh.recompile.spuro.application

import com.auth0.jwk.JwkProvider
import com.auth0.jwk.JwkProviderBuilder
import java.util.concurrent.TimeUnit


data class AppConfig(
    val host: String,
    val port: Int,
    val postgresDomain: String,
    val postgresPort: Int,
    val postgresDb: String,
    val postgresUser: String,
    val postgresPassword: String,
    val dataPath: String,

    val jwtPrivateKey: String = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCuRyoS+FOZ1wi860YdR7Nzwb08fsZ9OHqtLD4OflxQiKRa2QiAR7B+E9s9Vx+FD48NbJVIxM7wD21JjD9zvi94zaZKbb6eG8dXP6WCsB51aboP2lNaFBcKX6myYZR/UCD/jgBq2HnGBbGMJeE2WkTychqRod+T9E/yjGerYulaYU0BqajLXDyMdUfr+6odqZhA1NBosN9YMDct+SQ62VT+Ir+bqxxuJ86QFuFazLCg74RFBDfxl9nVwOKGmyXzcIpb/5tipjNBeSYL8RN3xwrrwloGrslBqEKvIdq/Vone6zQh8E+zqs3Yg/oN8SJ+Ux3iG8oXRodtlt+xqETt5lS1AgMBAAECggEADhT6/dhp7OrWrmk2W6RRCD/12f8Ga9TV+Msz4njsXaeE3EBgMvlX9gAFvZGeHuLQdM26zEv2yqf8dS5rbB9Id7LqRmZSujTVaSPf7Ezt0R/vZFuIU6V+7Rwoupyu4pCnce7X8so2IL2SCJiA96LYolx88BqL1ckucpNMxyjxYReMeKLwccy/RC051GvsYmjhkGQY8zfaBUtmneogvZI1dUCKfZu+jCciD9W+/PQ2pujvxpm3jcIzolUub3EJtSdprEuMK2GNOBvwPdXex7TFLd+L1WKq861Q4Ajn2euC26Z+khwkVeCHbVCfZv0a3a8mq/nh+e0ylksrkgN7xcuaCwKBgQDa/1C9v8kuc+K3RM+Ph8UXRz6cKyF0H8dgSy2RdQnNA+HmcA7m/645G8Orfi9XDJFX8ZALu3MFO9WKNMCAk+Si9i8ems8lDH8pElXwhQZLT1xxS5qvfTMQ9nxv+m61Myz8xKthvhNDDyV1+k7fVhGpQkADW8e2qmpn4l+0AhRDiwKBgQDLuYXlt0d96rg5UHstl6TvIqVwlNQs06R5hT1jpyO4DnXw+Na4ZcO1Enz8vCSC+rSgITOgn1mT6q9jBZH6tqFmk/JzNlEwZtvahHc2Tk/fjwU2lyKvFQIisZ9zxPXoxhKpImbFsFK2FdI21+4SMjB4UQhf/RzMrYceGbqeDpXQvwKBgAsWXgodSZw2dcX9j9yebRYOn1bcwCbW7QstAzOYD1T321oFVlvPmgx+IVvvWYo4sqsXKcnORbaAHwGORii8VBkECcKs58viZBW6PeudcIIjlHSP9VbpKcq0D/zDWxOFccOiWWLrcqI0hBsC/zdDbkV5ezAwV14iJpz30wyUBl6dAoGBAJvMEmj9w++4vBAgy0KvsNOsdEbnmmd5p1PDoJIANSHB9VJGirbUJFnqfKkvHOEJ5256VagllPS4yk346Y2Jc18mD4kqZeaVEtdG7IAcXZsDHiKEbGLmtw5fNijr3H+aUpUEGQJf+LEFeRC2C3vg5A5vMe9ue0LQBf/v/zZ2wv2zAoGANOi7LxyGJxyKB2yElWGCnISQM5mJ2BIxVNKAT/TbNyG46btMho3yKs5mQiCShsEIkTSlliY6J0cBCLBcmmIuP5Mw2FECRvck2eQLq3DshvVC+RRZw7UkEO2ESvG7ChwR2r8xPAcN9+PmMzFK7Q5RaBm+tXZ02ORKscQF9za4DVE=",
//    val jwtIssuer: String = "$host:$port",
    val jwtIssuer: String = "https://spuro.tailnet.absurd.cafe",
//    val jwtAudience: String = "$host:$port",
    val jwtAudience: String = "https://spuro.tailnet.absurd.cafe",
    val jwtRealm: String = "realm",

//    For debug
    val isDebug: Boolean = false,
    val dbInMemory: Boolean = false
) {
    val jdbcUrl
        get() = "jdbc:postgresql://$postgresDomain:$postgresPort/$postgresDb"

    val jwkProvider: JwkProvider = JwkProviderBuilder(jwtIssuer)
        .cached(10, 24, TimeUnit.HOURS)
        .rateLimited(10, 1, TimeUnit.MINUTES)
        .build()
}