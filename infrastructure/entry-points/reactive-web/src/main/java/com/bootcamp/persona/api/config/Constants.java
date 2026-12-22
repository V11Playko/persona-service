package com.bootcamp.persona.api.config;

public final class Constants {

    private Constants() {
    }

    public static final String PERSONAS_PATH = "/api/v1/personas";
    public static final String PERSONAS_BOOTCAMPS_PATH = PERSONAS_PATH + "/bootcamps";
    public static final String INSCRIPCIONES_MAS_INSCRITO_PATH = "/api/v1/inscripciones/bootcamps/mas-inscrito";
    public static final String CLAIM_EMAIL = "email";

    public static final String NOMBRE_OBLIGATORIO_MESSAGE = "El nombre de la persona es obligatorio";
    public static final String EDAD_INVALIDA_MESSAGE = "La edad es obligatoria y debe ser mayor a 0";
    public static final String PERSONA_YA_EXISTE_MESSAGE = "Ya existe una persona registrada con ese correo";
    public static final String PERSONA_NO_EXISTE_MESSAGE = "Primero debe registrar su perfil de persona";
    public static final String BOOTCAMPS_REQUERIDOS_MESSAGE = "Debe indicar al menos un bootcamp";
    public static final String BOOTCAMPS_REPETIDOS_MESSAGE = "No puede repetir bootcamps en la misma solicitud";
    public static final String YA_INSCRITO_MESSAGE = "Ya esta inscrito en uno o mas de esos bootcamps";
    public static final String LIMITE_INSCRIPCIONES_MESSAGE = "No puede estar inscrito en mas de 5 bootcamps";
    public static final String CHOQUE_FECHAS_MESSAGE = "Los bootcamps coinciden en fecha y duracion";
    public static final String BOOTCAMP_NO_EXISTE_MESSAGE = "Uno o mas bootcamps no existen";
    public static final String BOOTCAMP_SERVICIO_NO_DISPONIBLE_MESSAGE = "El servicio de bootcamps no esta disponible";
    public static final String SIN_INSCRIPCIONES_MESSAGE = "No hay bootcamps con personas inscritas";
    public static final String NO_AUTENTICADO_MESSAGE = "Token ausente, invalido o vencido";
    public static final String SIN_PERMISOS_MESSAGE = "No tiene permisos para esta operacion";
    public static final String PETICION_INVALIDA_MESSAGE = "La peticion no es valida";
    public static final String ERROR_INTERNO_MESSAGE = "Error interno del servidor";
}
