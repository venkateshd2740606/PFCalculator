package com.pfcalculator.domain.engine

import kotlin.math.pow

data class MaturityResult(
    val totalCorpus: Double,
    val monthlyContribution: Double,
    val totalEmployeeContribution: Double,
    val totalEmployerContribution: Double,
    val totalContributions: Double,
    val totalInterest: Double
)

data class WithdrawalResult(
    val projectedBalance: Double,
    val totalNewContributions: Double,
    val totalInterest: Double
)

object PfEngine {

    fun calculateMaturity(
        monthlyBasicSalary: Double,
        employeePfPercent: Double,
        employerPfPercent: Double,
        yearsOfService: Int,
        annualInterestRate: Double
    ): MaturityResult? {
        if (monthlyBasicSalary <= 0 || yearsOfService <= 0) return null
        val months = yearsOfService * 12
        val employeeMonthly = monthlyBasicSalary * employeePfPercent / 100.0
        val employerMonthly = monthlyBasicSalary * employerPfPercent / 100.0
        val monthlyContribution = employeeMonthly + employerMonthly
        val monthlyRate = annualInterestRate / 12.0 / 100.0

        val totalCorpus = if (monthlyRate == 0.0) {
            monthlyContribution * months
        } else {
            monthlyContribution * ((1 + monthlyRate).pow(months) - 1) / monthlyRate
        }

        val totalEmployee = employeeMonthly * months
        val totalEmployer = employerMonthly * months
        val totalContributions = totalEmployee + totalEmployer

        return MaturityResult(
            totalCorpus = totalCorpus,
            monthlyContribution = monthlyContribution,
            totalEmployeeContribution = totalEmployee,
            totalEmployerContribution = totalEmployer,
            totalContributions = totalContributions,
            totalInterest = totalCorpus - totalContributions
        )
    }

    fun calculateWithdrawal(
        currentBalance: Double,
        yearsRemaining: Int,
        monthlyContribution: Double,
        annualInterestRate: Double
    ): WithdrawalResult? {
        if (yearsRemaining <= 0 || currentBalance < 0 || monthlyContribution < 0) return null
        val months = yearsRemaining * 12
        val monthlyRate = annualInterestRate / 12.0 / 100.0
        val growthFactor = if (monthlyRate == 0.0) 1.0 else (1 + monthlyRate).pow(months)

        val fromBalance = currentBalance * growthFactor
        val fromContributions = if (monthlyRate == 0.0) {
            monthlyContribution * months
        } else {
            monthlyContribution * ((growthFactor - 1) / monthlyRate)
        }

        val projectedBalance = fromBalance + fromContributions
        val totalNewContributions = monthlyContribution * months
        val totalContributions = currentBalance + totalNewContributions

        return WithdrawalResult(
            projectedBalance = projectedBalance,
            totalNewContributions = totalNewContributions,
            totalInterest = projectedBalance - totalContributions
        )
    }
}
