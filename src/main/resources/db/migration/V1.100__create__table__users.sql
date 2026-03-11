create table if not exists "public"."spuro_users"
(
    "id"            uuid
        constraint spuro_users__not_null__id not null,
    "username"      varchar(1024)
        constraint spuro_users__not_null__username not null,
    "email"         varchar(1024)
        constraint spuro_users__not_null__email not null,
    "password_hash" varchar(2048)
        constraint spuro_users__not_null__password_hash not null,
    "avatar_id"     varchar(1024),

--     primary key constraints
    constraint "spuro_users__pkey" primary key ("id"),

--     unique constraints
    CONSTRAINT "spuro_users__unique__username" unique ("username"),
    CONSTRAINT "spuro_users__unique__email" unique ("email")
);

alter table "public"."spuro_users"
    owner to "spuro";