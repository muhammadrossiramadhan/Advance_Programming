package exception;

/**
 * Exception khusus yang dilempar saat terjadi kesalahan operasi CRUD
 * pada struktur graf PetaKota (misal: duplikasi kode perempatan,
 * menghapus simpul di bawah batas minimum, atau data graf tidak konsisten).
 */
public class OperasiPetaException extends SistemRambuException {

    public OperasiPetaException(String pesanError) {
        super(pesanError);
    }

    public OperasiPetaException(String pesanError, Throwable cause) {
        super(pesanError, cause);
    }
}
