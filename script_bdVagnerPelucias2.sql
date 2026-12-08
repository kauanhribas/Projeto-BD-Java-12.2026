-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema bdVagnerPelucias
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema bdVagnerPelucias
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `bdVagnerPelucias` DEFAULT CHARACTER SET utf8 ;
USE `bdVagnerPelucias` ;

-- -----------------------------------------------------
-- Table `bdVagnerPelucias`.`usuarios`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bdVagnerPelucias`.`usuarios` (
  `idUsuario` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(45) NULL,
  `email` VARCHAR(45) NULL,
  `senha` VARCHAR(45) NULL,
  `cpf` CHAR(11) NOT NULL,
  `dataNascimento` DATE NULL,
  PRIMARY KEY (`idUsuario`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `bdVagnerPelucias`.`colecoes`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bdVagnerPelucias`.`colecoes` (
  `idColecao` INT NOT NULL AUTO_INCREMENT,
  `tituloColecao` VARCHAR(45) NULL,
  `descricaoColecao` TEXT NULL,
  `dataLancamento` DATE NULL,
  PRIMARY KEY (`idColecao`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `bdVagnerPelucias`.`pelucias`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bdVagnerPelucias`.`pelucias` (
  `idPelucia` INT NOT NULL AUTO_INCREMENT,
  `tituloPelucia` VARCHAR(45) NULL,
  `descricaoPelucia` TEXT NULL,
  `valor` DECIMAL(4,2) NULL,
  `colecoes_idColecao` INT NOT NULL,
  PRIMARY KEY (`idPelucia`),
  INDEX `fk_pelucias_colecoes1_idx` (`colecoes_idColecao` ASC),
  CONSTRAINT `fk_pelucias_colecoes1`
    FOREIGN KEY (`colecoes_idColecao`)
    REFERENCES `bdVagnerPelucias`.`colecoes` (`idColecao`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `bdVagnerPelucias`.`carrinhos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bdVagnerPelucias`.`carrinhos` (
  `idCarrinho` INT NOT NULL AUTO_INCREMENT,
  `status` VARCHAR(45) NULL,
  `usuarios_idUsuario` INT NOT NULL,
  PRIMARY KEY (`idCarrinho`),
  INDEX `fk_carrinhos_usuarios1_idx` (`usuarios_idUsuario` ASC),
  CONSTRAINT `fk_carrinhos_usuarios1`
    FOREIGN KEY (`usuarios_idUsuario`)
    REFERENCES `bdVagnerPelucias`.`usuarios` (`idUsuario`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `bdVagnerPelucias`.`compras`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bdVagnerPelucias`.`compras` (
  `idCompra` INT NOT NULL AUTO_INCREMENT,
  `dataCompra` DATE NULL,
  `valorCompra` DECIMAL(5,2) NULL,
  `carrinhos_idCarrinho` INT NOT NULL,
  PRIMARY KEY (`idCompra`, `carrinhos_idCarrinho`),
  INDEX `fk_compras_carrinhos1_idx` (`carrinhos_idCarrinho` ASC),
  CONSTRAINT `fk_compras_carrinhos1`
    FOREIGN KEY (`carrinhos_idCarrinho`)
    REFERENCES `bdVagnerPelucias`.`carrinhos` (`idCarrinho`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `bdVagnerPelucias`.`carrinhoPelucias`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `bdVagnerPelucias`.`carrinhoPelucias` (
  `carrinhos_idCarrinho` INT NOT NULL,
  `pelucias_idPelucia` INT NOT NULL,
  PRIMARY KEY (`carrinhos_idCarrinho`, `pelucias_idPelucia`),
  INDEX `fk_carrinhos_has_pelucias_pelucias1_idx` (`pelucias_idPelucia` ASC),
  INDEX `fk_carrinhos_has_pelucias_carrinhos1_idx` (`carrinhos_idCarrinho` ASC),
  CONSTRAINT `fk_carrinhos_has_pelucias_carrinhos1`
    FOREIGN KEY (`carrinhos_idCarrinho`)
    REFERENCES `bdVagnerPelucias`.`carrinhos` (`idCarrinho`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_carrinhos_has_pelucias_pelucias1`
    FOREIGN KEY (`pelucias_idPelucia`)
    REFERENCES `bdVagnerPelucias`.`pelucias` (`idPelucia`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
