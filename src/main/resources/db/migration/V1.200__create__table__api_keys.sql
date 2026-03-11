create table if not exists "public"."spuro_api_keys"
(
    "id"          uuid
        constraint spuro_api_keys__not_null__id not null,
    "user_id"     uuid
        constraint spuro_api_keys__not_null__user_id not null,
    "key_name"    varchar(1024)
        constraint spuro_api_keys__not_null__key_name not null,
    "key_value"   varchar(1024)
        constraint spuro_api_keys__not_null__key_value not null,
    "permissions" integer[]
        constraint spuro_api_keys__not_null__permissions not null,

--     primary key constraints
    constraint "spuro_api_keys__pkey" primary key ("id"),

--     unique constraints
    CONSTRAINT "spuro_api_keys__unique__key_name" unique ("key_name"),
    CONSTRAINT "spuro_api_keys__unique__key_value" unique ("key_value"),

--     foreign keys constraint
    constraint "spuro_api_keys__fk__user_id" foreign key ("user_id")
        references "public"."spuro_users" ("id") match simple
        on update restrict
        on delete cascade
);

alter table "public"."spuro_api_keys"
    owner to "spuro";
