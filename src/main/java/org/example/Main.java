package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CompoundInterestVisualizer::new);
    }
}

class CompoundInterestVisualizer {
    private JFrame frame;
    private JTextField initialAmountField;
    private JTextField growthRateField;
    private JTextField iterationsField;
    private JTextArea resultArea;
    private JPanel mainContentPanel; // 用于切换数据和图表内容

    public CompoundInterestVisualizer() {
        frame = new JFrame("复利增长可视化工具");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout());

        // 输入面板
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        inputPanel.add(new JLabel("初始金额:"));
        initialAmountField = new JTextField(8);
        initialAmountField.setText("100");
        inputPanel.add(initialAmountField);

        inputPanel.add(new JLabel("增长率 (%):"));
        growthRateField = new JTextField(8);
        growthRateField.setText("1");
        inputPanel.add(growthRateField);

        inputPanel.add(new JLabel("增长次数:"));
        iterationsField = new JTextField(8);
        iterationsField.setText("100");
        inputPanel.add(iterationsField);

        JButton calculateButton = new JButton("计算");
        calculateButton.addActionListener(new CalculateAction());
        inputPanel.add(calculateButton);

        frame.add(inputPanel, BorderLayout.NORTH);

        // 主内容面板
        mainContentPanel = new JPanel(new BorderLayout());
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        mainContentPanel.add(scrollPane, BorderLayout.CENTER);
        frame.add(mainContentPanel, BorderLayout.CENTER);

        // 右侧按钮面板
        JPanel rightButtonPanel = new JPanel();
        rightButtonPanel.setLayout(new BoxLayout(rightButtonPanel, BoxLayout.Y_AXIS));

        JButton dataButton = new JButton("数据");
        dataButton.addActionListener(e -> showDataView());
        rightButtonPanel.add(dataButton);

        JButton chartButton = new JButton("图表");
        chartButton.addActionListener(new ChartAction());
        rightButtonPanel.add(chartButton);

        frame.add(rightButtonPanel, BorderLayout.EAST);

        frame.setVisible(true);
    }

    private void showDataView() {
        mainContentPanel.removeAll(); // 清空主内容面板
        JScrollPane scrollPane = new JScrollPane(resultArea);
        mainContentPanel.add(scrollPane, BorderLayout.CENTER); // 添加数据视图
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private class CalculateAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            resultArea.setText(""); // 清空结果
            try {
                double initialAmount = Double.parseDouble(initialAmountField.getText());
                double growthRate = Double.parseDouble(growthRateField.getText()) / 100;
                int iterations = Integer.parseInt(iterationsField.getText());
                double amount = initialAmount;

                for (int i = 1; i <= iterations; i++) {
                    amount *= (1 + growthRate);
                    resultArea.append(String.format("第 %d 次: %.2f%n", i, amount));
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "请输入有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class ChartAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                double initialAmount = Double.parseDouble(initialAmountField.getText());
                double growthRate = Double.parseDouble(growthRateField.getText()) / 100;
                int iterations = Integer.parseInt(iterationsField.getText());

                // 创建数据集
                XYSeries series = new XYSeries("复利增长");
                double amount = initialAmount;
                for (int i = 0; i <= iterations; i++) {
                    series.add(i, amount);
                    amount *= (1 + growthRate);
                }
                XYSeriesCollection dataset = new XYSeriesCollection(series);

                // 创建图表
                JFreeChart chart = ChartFactory.createXYLineChart(
                        "复利增长图表",
                        "次数",
                        "金额",
                        dataset
                );

                // 显示图表
                mainContentPanel.removeAll(); // 清空主内容面板
                mainContentPanel.add(new ChartPanel(chart), BorderLayout.CENTER); // 添加图表视图
                mainContentPanel.revalidate();
                mainContentPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "请输入有效的数字！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
