\getenv nombre UTIL_ALTA_NOMBRE
\getenv documento UTIL_ALTA_DOCUMENTO
\set domicilio ''
\set telefono ''
\getenv domicilio UTIL_ALTA_DOMICILIO
\getenv telefono UTIL_ALTA_TELEFONO
\getenv ciudad UTIL_ALTA_CIUDAD
\getenv login UTIL_ALTA_LOGIN
\getenv clave UTIL_ALTA_CLAVE

BEGIN;

WITH titular AS (
    INSERT INTO inmobiliaria.persona
        (razonsocial_persona, tipodoc_persona, nrodoc_persona, direccion_persona,
         telefono_persona, tipo_persona, id_ciudad_persona)
    VALUES (convert_from(decode(:'nombre', 'base64'), 'UTF8'), 'CUIT',
            convert_from(decode(:'documento', 'base64'), 'UTF8'),
            NULLIF(convert_from(decode(:'domicilio', 'base64'), 'UTF8'), ''),
            NULLIF(convert_from(decode(:'telefono', 'base64'), 'UTF8'), ''),
            'Titular', :'ciudad'::integer)
    RETURNING id_persona
)
INSERT INTO inmobiliaria.usuario (nombre_usuario, clave_usuario, id_persona_usuario)
SELECT convert_from(decode(:'login', 'base64'), 'UTF8'),
       convert_from(decode(:'clave', 'base64'), 'UTF8'), id_persona FROM titular;

INSERT INTO inmobiliaria.sector (nombre_sector) VALUES ('Sin clasificar');
SELECT setval('inmobiliaria.provincia_id_provincia_seq', max(id_provincia))
FROM inmobiliaria.provincia;
SELECT setval('inmobiliaria.ciudad_id_ciudad_seq', max(id_ciudad))
FROM inmobiliaria.ciudad;

COMMIT;
