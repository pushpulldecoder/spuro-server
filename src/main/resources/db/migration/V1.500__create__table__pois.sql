create table if not exists "public".spuro_pois
(
    "id"        bigserial
        constraint "spuro_spuro_pois__not_null__id" not null,
    "user_id"   uuid
        constraint "spuro_spuro_pois__not_null__user_id" not null,
    "geofence"  geometry(polygon, 4326)
        constraint "spuro_spuro_pois__not_null__geofence" not null,
    "name"      varchar(2048)
        constraint "spuro_spuro_pois__not_null__name" not null,
    "center"    geometry(point, 4326)
        constraint "spuro_spuro_pois__not_null__center" not null,
    "magnetize" bool
        constraint "spuro_spuro_pois__not_null__magnetize" not null
);

alter table "public".spuro_pois
    owner to spuro;
