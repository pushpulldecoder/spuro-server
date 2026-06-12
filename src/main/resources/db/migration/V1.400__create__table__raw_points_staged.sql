create table if not exists "public".spuro_points
(
    "id"
    bigserial
    constraint
    "points__not_null__id"
    not
    null,
    "user_id"
    uuid
    constraint
    "points__not_null__user_id"
    not
    null,
    "coordinate"
    geometry
(
    Point,
    4326
)
    constraint "points__not_null__coordinate" not null,
    "altitude" real,
    "accuracy" real,
    "timestamp" timestamp with time zone
                              constraint "points__not_null__timestamp" not null,
                              "speed" real,
                              "direction" real,
                              "beacon" varchar (2048),
    "battery" real,
    "is_charging" boolean,

--      primary key constraints
    constraint "points__pkey" primary key
(
    "id"
),

--      unique constraints
    constraint "points__unique__user_id__timestamp__beacon" unique
(
    user_id,
    timestamp,
    beacon
),

--      foreign keys constraints
    constraint "points__fk__user_id" foreign key
(
    "user_id"
)
    references "public"."spuro_users"
(
    "id"
) match simple
                          on update restrict
                          on delete cascade
    );

alter table "public".spuro_points
    owner to spuro;
