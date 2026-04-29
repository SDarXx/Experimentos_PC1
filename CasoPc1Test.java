import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class CasoPc1Test {

    @Test
    void matricula_inicia_en_estado_activa() {
        // Arrange
        Estudiante estudiante = new Estudiante("Ana", "Perez", "E001", "ana@uni.edu", "Sistemas");
        Curso curso = new Curso("Algoritmos", "CS101", 4, 120.0);
        PeriodoAcademico periodo = new PeriodoAcademico("2026-I", LocalDate.now(), LocalDate.now().plusMonths(4));

        // Act
        Matricula matricula = new Matricula(estudiante, curso, periodo);

        // Assert
        assertEquals("Activa", matricula.getEstado());
    }

    @Test
    void costo_total_aplica_descuento_cuando_creditos_son_mayor_o_igual_a_cinco() {
        // Arrange
        Estudiante estudiante = new Estudiante("Luis", "Ramos", "E002", "luis@uni.edu", "Industrial");
        Curso curso = new Curso("Fisica", "FI200", 5, 100.0);
        PeriodoAcademico periodo = new PeriodoAcademico("2026-I", LocalDate.now(), LocalDate.now().plusMonths(4));

        // Act
        Matricula matricula = new Matricula(estudiante, curso, periodo);

        // Assert
        assertEquals(475.0, matricula.getCostoTotal(), 0.0001);
    }

    @Test
    void retirar_fuera_de_siete_dias_mantiene_estado_activa() {
        // Arrange
        Estudiante estudiante = new Estudiante("Maria", "Lopez", "E003", "maria@uni.edu", "Civil");
        Curso curso = new Curso("Calculo", "MA101", 3, 150.0);
        PeriodoAcademico periodo = new PeriodoAcademico("2026-I", LocalDate.now(), LocalDate.now().plusMonths(4));
        Matricula matricula = new Matricula(estudiante, curso, periodo);
        LocalDate fechaRetiro = LocalDate.now().plusDays(8);

        // Act
        matricula.retirarCurso(fechaRetiro);

        // Assert
        assertEquals("Activa", matricula.getEstado());
    }

    @Test
    void flujo_integral_matricular_y_retirar_en_plazo() {
        // Arrange
        Estudiante estudiante = new Estudiante("Diego", "Soto", "E004", "diego@uni.edu", "Sistemas");
        Curso curso = new Curso("BaseDatos", "BD150", 4, 200.0);
        PeriodoAcademico periodo = new PeriodoAcademico("2026-I", LocalDate.now(), LocalDate.now().plusMonths(4));
        Matricula matricula = new Matricula(estudiante, curso, periodo);
        LocalDate fechaRetiro = LocalDate.now().plusDays(3);

        // Act
        matricula.retirarCurso(fechaRetiro);

        // Assert
        assertEquals("Retirada", matricula.getEstado());
        assertEquals(800.0, matricula.getCostoTotal(), 0.0001);
    }
}
