package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;

import java.util.Map;

/**
* Interface de estratégia para regras de validação de claims JWT. 
* Cada implementação encapsula uma única responsabilidade de validação (SRP + OCP). 
*/
public interface ValidationRule {

	/**
	* Valida o mapa de claims fornecido. 
	*
	* @param claims os claims do JWT analisados
	* @return um {@link ValidationResult} indicando sucesso ou falha, com o motivo
	*/	
    ValidationResult validate(Map<String, Object> claims);
}
