package pe.edu.untels.bicisafe.incidentes.service;

/**
 * Port for optional incident photo storage. Implementations upload the bytes to an
 * external provider and return the public URL; only that URL is persisted in the DB.
 */
public interface ProveedorFotos {

    /**
     * @param contenido    validated, compressed image bytes
     * @param nombreArchivo original file name (used to infer the extension)
     * @param contentType  image MIME type (JPG or PNG)
     * @return public URL where the image can be retrieved
     */
    String subirFoto(byte[] contenido, String nombreArchivo, String contentType);
}
