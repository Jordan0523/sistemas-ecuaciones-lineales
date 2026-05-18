# ==============================================
# PROYECTO MÉTODOS NUMÉRICOS
# Resolución de Sistemas de Ecuaciones
# ==============================================

import copy


# ==============================================
# FUNCIONES VISUALES
# ==============================================

def mostrar_titulo():

    print("\n==================================================")
    print("      RESOLUCIÓN DE SISTEMAS DE ECUACIONES")
    print("               MÉTODOS NUMÉRICOS")
    print("==================================================\n")

    print("Métodos implementados:")
    print("- Método de Gauss-Jordan")
    print("- Método de la Inversa")


def menu_principal():

    print("\n==================================================")
    print("                  MENÚ PRINCIPAL")
    print("==================================================\n")

    print("1. Resolver sistema del proyecto")
    print("2. Ingresar sistema personalizado")
    print("3. Salir")

    print("\n==================================================")

    return input("Seleccione una opción: ")


def menu_metodos():

    print("\n==================================================")
    print("           MÉTODOS DISPONIBLES")
    print("==================================================\n")

    print("1. Método de Gauss-Jordan")
    print("2. Método de la Inversa")
    print("3. Volver al menú principal")

    print("\n==================================================")

    return input("Seleccione una opción: ")


# ==============================================
# FUNCIONES AUXILIARES
# ==============================================

def pedir_numero(mensaje):

    while True:

        try:

            valor = float(input(mensaje))
            return valor

        except:
            print("ERROR: Debe ingresar un número válido.")


def obtener_variables(n):

    if n == 2:
        return ["x", "y"]

    elif n == 3:
        return ["x", "y", "z"]

    elif n == 4:
        return ["w", "x", "y", "z"]

    elif n == 5:
        return ["v", "w", "x", "y", "z"]


# ==============================================
# MOSTRAR SISTEMA Y MATRICES
# ==============================================

def mostrar_sistema(matriz, independientes, variables):

    print("\n==================================================")
    print("                SISTEMA DE ECUACIONES")
    print("==================================================\n")

    n = len(matriz)

    for i in range(n):

        ecuacion = ""

        for j in range(n):

            coef = matriz[i][j]
            variable = variables[j]

            if coef == 0:
                continue

            if coef == 1:
                termino = variable

            elif coef == -1:
                termino = f"-{variable}"

            else:
                termino = f"{coef}{variable}"

            if ecuacion == "":
                ecuacion += termino

            elif coef > 0:
                ecuacion += f" + {termino}"

            else:
                ecuacion += f" - {str(termino)[1:]}"

        ecuacion += f" = {independientes[i]}"

        print(ecuacion)


def mostrar_matriz(matriz, independientes):

    print("\n==================================================")
    print("                MATRIZ AUMENTADA")
    print("==================================================\n")

    n = len(matriz)

    for i in range(n):

        print("[ ", end="")

        for j in range(n):
            print(f"{matriz[i][j]:8.2f}", end=" ")

        print(f"| {independientes[i]:8.2f} ]")


def mostrar_matriz_simple(matriz):

    n = len(matriz)

    for i in range(n):

        print("[ ", end="")

        for j in range(n):
            print(f"{matriz[i][j]:8.2f}", end=" ")

        print("]")


def mostrar_resultados(soluciones, variables, metodo):

    print("\n==================================================")
    print("               RESULTADOS FINALES")
    print("==================================================\n")

    print(f"Método utilizado: {metodo}\n")

    for i in range(len(soluciones)):
        print(f"{variables[i]} = {soluciones[i]:.4f}")

    print("\n==================================================")


# ==============================================
# MÉTODO DE GAUSS-JORDAN
# ==============================================

def gauss_jordan(matriz, independientes):

    print("\n==================================================")
    print("          MÉTODO DE GAUSS-JORDAN")
    print("==================================================")

    n = len(matriz)

    A = copy.deepcopy(matriz)
    B = copy.deepcopy(independientes)

    print("\nMatriz inicial:")

    mostrar_matriz(A, B)

    for i in range(n):

        pivote = A[i][i]

        if pivote == 0:
            print("\nERROR: División entre cero.")
            return None

        print(f"\nPaso {i + 1}:")
        print(f"Normalizando fila {i + 1}")

        # Normalizar fila pivote
        for j in range(n):
            A[i][j] /= pivote

        B[i] /= pivote

        mostrar_matriz(A, B)

        print(f"\nEliminando elementos de la columna {i + 1}")

        # Hacer ceros en otras filas
        for k in range(n):

            if k != i:

                factor = A[k][i]

                for j in range(n):
                    A[k][j] -= factor * A[i][j]

                B[k] -= factor * B[i]

        mostrar_matriz(A, B)

    return B


# ==============================================
# MÉTODO DE LA INVERSA
# ==============================================

def matriz_inversa(matriz):

    print("\n==================================================")
    print("           MÉTODO DE LA INVERSA")
    print("==================================================")

    n = len(matriz)

    A = copy.deepcopy(matriz)

    # Crear matriz identidad
    identidad = []

    for i in range(n):

        fila = []

        for j in range(n):

            if i == j:
                fila.append(1.0)
            else:
                fila.append(0.0)

        identidad.append(fila)

    # Aplicar Gauss-Jordan
    for i in range(n):

        pivote = A[i][i]

        if pivote == 0:
            print("\nERROR: La matriz no tiene inversa.")
            return None

        # Normalizar fila pivote
        for j in range(n):

            A[i][j] /= pivote
            identidad[i][j] /= pivote

        # Hacer ceros en otras filas
        for k in range(n):

            if k != i:

                factor = A[k][i]

                for j in range(n):

                    A[k][j] -= factor * A[i][j]
                    identidad[k][j] -= factor * identidad[i][j]

    print("\nMatriz inversa obtenida:\n")

    mostrar_matriz_simple(identidad)

    return identidad


def multiplicar_matriz_vector(matriz, vector):

    n = len(matriz)

    resultado = []

    for i in range(n):

        suma = 0

        for j in range(n):
            suma += matriz[i][j] * vector[j]

        resultado.append(suma)

    return resultado


# ==============================================
# EJECUCIÓN DE MÉTODOS
# ==============================================

def ejecutar_metodo(matriz, independientes, variables):

    while True:

        opcion = menu_metodos()

        # Método Gauss-Jordan
        if opcion == "1":

            soluciones = gauss_jordan(matriz, independientes)

            if soluciones is not None:

                mostrar_resultados(
                    soluciones,
                    variables,
                    "Gauss-Jordan"
                )

            input("\nPresione ENTER para continuar...")
            break

        # Método de la Inversa
        elif opcion == "2":

            inversa = matriz_inversa(matriz)

            if inversa is not None:

                soluciones = multiplicar_matriz_vector(
                    inversa,
                    independientes
                )

                mostrar_resultados(
                    soluciones,
                    variables,
                    "Método de la Inversa"
                )

            input("\nPresione ENTER para continuar...")
            break

        elif opcion == "3":
            break

        else:
            print("\nERROR: Seleccione una opción válida.")


# ==============================================
# SISTEMA DEL PROYECTO
# ==============================================

def cargar_sistema_proyecto():

    matriz = [
        [3, 2, 1, 4],
        [2, 1, 3, 2],
        [1, 3, 2, 1],
        [1, 2, 1, 2]
    ]

    independientes = [110, 90, 85, 95]

    variables = ["w", "x", "y", "z"]

    mostrar_sistema(matriz, independientes, variables)

    mostrar_matriz(matriz, independientes)

    ejecutar_metodo(matriz, independientes, variables)


# ==============================================
# SISTEMA PERSONALIZADO
# ==============================================

def ingresar_sistema():

    print("\n==================================================")
    print("        INGRESO DE SISTEMA PERSONALIZADO")
    print("==================================================\n")

    while True:

        try:

            n = int(input("Ingrese la cantidad de variables (2-5): "))

            if 2 <= n <= 5:
                break

            else:
                print("ERROR: La cantidad debe estar entre 2 y 5.")

        except:
            print("ERROR: Debe ingresar un número válido.")

    variables = obtener_variables(n)

    matriz = []
    independientes = []

    print("\nIngrese los coeficientes del sistema:\n")

    for i in range(n):

        fila = []

        print(f"Ecuación #{i + 1}")

        for j in range(n):

            valor = pedir_numero(
                f"Ingrese coeficiente de {variables[j]}: "
            )

            fila.append(valor)

        independiente = pedir_numero(
            "Ingrese el término independiente: "
        )

        matriz.append(fila)
        independientes.append(independiente)

        print()

    mostrar_sistema(matriz, independientes, variables)

    mostrar_matriz(matriz, independientes)

    ejecutar_metodo(matriz, independientes, variables)


# ==============================================
# FUNCIÓN PRINCIPAL
# ==============================================

def main():

    while True:

        mostrar_titulo()

        opcion = menu_principal()

        if opcion == "1":

            cargar_sistema_proyecto()

        elif opcion == "2":

            ingresar_sistema()

        elif opcion == "3":

            print("\nSaliendo del programa...")
            print("Programa finalizado correctamente.")
            print("Gracias por utilizar el sistema.")

            break

        else:

            print("\nERROR: Seleccione una opción válida.")
            input("Presione ENTER para continuar...")


# ==============================================
# EJECUTAR PROGRAMA
# ==============================================

main()