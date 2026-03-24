package com.interaction.contextual;

import com.compiler.models.tokensLexicos.TokenValor;
import com.core.reglasNegocio.Arquitectura;
import com.interaction.contextual.types.DataType;
import com.interaction.contextual.types.FormatType;

public class DataContext {

        protected final DataType dataType;
        protected final FormatType formatType;
        protected final byte tamañoBytes;

        public DataContext( DataType dataType, FormatType formatType ) {
            this.dataType = dataType;
            this.formatType = formatType;
            tamañoBytes = calcularTamaños( dataType );
        }

        public DataContext( TokenValor token ){
            this( token.getDataType(), token.getFormatType() );
        }

        private byte calcularTamaños ( DataType dataType ) {
            switch (dataType) {
                case ENTERO, REAL:
                    return 4;
                case CARACTER, BOOLEANO:
                    return 1;
                case DOUBLE, LONG:
                    return 8;
                default:
                    return Arquitectura.getTamDirsBytes(); //Dirección de memoria
            }
        }

}