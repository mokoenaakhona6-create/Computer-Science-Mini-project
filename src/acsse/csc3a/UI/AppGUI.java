package acsse.csc3a.UI;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import acsse.csc3a.graph.GraphBuilder;
import acsse.csc3a.graph.ImageCell;
import acsse.csc3a.graph.ImageGraph;
import acsse.csc3a.graph.Node;
import acsse.csc3a.image.DamageDetector;
import acsse.csc3a.image.ImageLoader;
import acsse.csc3a.image.SimilarityResult;
import acsse.csc3a.image.SimilarityScorer;
import acsse.csc3a.path_finding.Dijkstra;
import acsse.csc3a.structures.ArrayListDS;
import acsse.csc3a.structures.SimpleList;
import acsse.csc3a.utils.Constants;

public class AppGUI {
	private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.0");

	private final JFrame frame;
	private final ImagePanel imagePanel;
	private final JTextArea reportArea;
	private final JLabel primaryLabel;
	private final JLabel compareLabel;
	private final GraphBuilder graphBuilder;
	private final ImageLoader imageLoader;
	private final DamageDetector damageDetector;
	private final SimilarityScorer similarityScorer;
	private final Dijkstra dijkstra;

	private BufferedImage primaryImage;
	private ImageGraph primaryGraph;
	private ImageGraph comparisonGraph;
	private ImageCell startCell;
	private ImageCell endCell;

	public AppGUI() {
		graphBuilder = new GraphBuilder();
		imageLoader = new ImageLoader();
		damageDetector = new DamageDetector();
		similarityScorer = new SimilarityScorer();
		dijkstra = new Dijkstra();

		frame = new JFrame("Aerial Road and Pothole Graph Explorer");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLayout(new BorderLayout(12, 12));
		frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		imagePanel = new ImagePanel();
		imagePanel.addMouseListener(new SelectionListener());

		reportArea = new JTextArea();
		reportArea.setEditable(false);
		reportArea.setLineWrap(true);
		reportArea.setWrapStyleWord(true);
		reportArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
		reportArea.setText("""
				Load an aerial image to build the graph.
				Click once to set a start point and again to set a destination.
				Then run Dijkstra to find a safer route that avoids pothole-heavy cells.

				Optional: load a second image to compare graph signatures for similarity detection.
				""");

		primaryLabel = new JLabel("Primary image: none");
		compareLabel = new JLabel("Comparison image: none");

		frame.add(buildToolbar(), BorderLayout.NORTH);
		frame.add(new JScrollPane(imagePanel), BorderLayout.CENTER);
		frame.add(buildSidebar(), BorderLayout.EAST);
		frame.setPreferredSize(new Dimension(Constants.PANEL_WIDTH, Constants.PANEL_HEIGHT));
		frame.pack();
		frame.setLocationRelativeTo(null);
	}

	public void show() {
		if (!frame.isVisible()) {
			frame.setVisible(true);
		} else {
			frame.toFront();
			frame.requestFocus();
		}
	}

	private JPanel buildToolbar() {
		JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

		JButton loadPrimaryButton = new JButton("Load Main Aerial Image");
		JButton loadCompareButton = new JButton("Load Similarity Image");
		JButton routeButton = new JButton("Run Dijkstra Route");
		JButton similarityButton = new JButton("Compare Images");
		JButton resetButton = new JButton("Reset Points");

		loadPrimaryButton.addActionListener(event -> loadPrimaryImage());
		loadCompareButton.addActionListener(event -> loadComparisonImage());
		routeButton.addActionListener(event -> computeRoute());
		similarityButton.addActionListener(event -> compareImages());
		resetButton.addActionListener(event -> resetSelections());

		toolbar.add(loadPrimaryButton);
		toolbar.add(loadCompareButton);
		toolbar.add(routeButton);
		toolbar.add(similarityButton);
		toolbar.add(resetButton);
		return toolbar;
	}

	private JPanel buildSidebar() {
		JPanel sidebar = new JPanel();
		sidebar.setPreferredSize(new Dimension(Constants.SIDEBAR_WIDTH, Constants.PANEL_HEIGHT));
		sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

		JLabel title = new JLabel("Project Dashboard", SwingConstants.LEFT);
		title.setFont(new Font("SansSerif", Font.BOLD, 18));
		title.setAlignmentX(JLabel.LEFT_ALIGNMENT);
		primaryLabel.setAlignmentX(JLabel.LEFT_ALIGNMENT);
		compareLabel.setAlignmentX(JLabel.LEFT_ALIGNMENT);

		JScrollPane scrollPane = new JScrollPane(reportArea);
		scrollPane.setAlignmentX(JScrollPane.LEFT_ALIGNMENT);
		scrollPane.setPreferredSize(new Dimension(Constants.SIDEBAR_WIDTH - 20, 540));

		sidebar.add(title);
		sidebar.add(gap(10));
		sidebar.add(primaryLabel);
		sidebar.add(gap(6));
		sidebar.add(compareLabel);
		sidebar.add(gap(10));
		sidebar.add(scrollPane);
		return sidebar;
	}

	private JPanel gap(int height) {
		JPanel spacer = new JPanel();
		spacer.setOpaque(false);
		spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
		spacer.setPreferredSize(new Dimension(10, height));
		return spacer;
	}

	private void loadPrimaryImage() {
		File file = chooseImage("Choose the main aerial image");
		if (file == null) {
			return;
		}

		try {
			primaryImage = imageLoader.load(file);
			primaryGraph = graphBuilder.buildFromImage(primaryImage);
			imagePanel.setPrimaryImage(primaryImage);
			imagePanel.setPotholes(damageDetector.detectPotholes(primaryGraph));
			primaryLabel.setText("Primary image: " + file.getName());
			resetSelections();
			reportArea.setText(buildGraphSummary(primaryGraph, "Main image loaded and converted into a graph."));
		} catch (IOException exception) {
			showError("Unable to load the main image.\n" + exception.getMessage());
		}
	}

	private void loadComparisonImage() {
		File file = chooseImage("Choose the image to compare");
		if (file == null) {
			return;
		}

		try {
			comparisonGraph = graphBuilder.buildFromImage(imageLoader.load(file));
			compareLabel.setText("Comparison image: " + file.getName());
			reportArea
					.setText(buildGraphSummary(comparisonGraph, "Comparison image loaded and converted into a graph."));
		} catch (IOException exception) {
			showError("Unable to load the comparison image.\n" + exception.getMessage());
		}
	}

	private File chooseImage(String title) {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle(title);
		chooser.setFileFilter(new FileNameExtensionFilter("Image files", "png", "jpg", "jpeg", "bmp"));
		int result = chooser.showOpenDialog(frame);
		return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
	}

	private void computeRoute() {
		if (primaryGraph == null) {
			showError("Load the main aerial image first.");
			return;
		}
		if (startCell == null || endCell == null) {
			showError("Click on the image to set both a start point and an end point.");
			return;
		}

		SimpleList<String> route = dijkstra.shortestPath(primaryGraph.getGraph(), startCell.vertexId(),
				endCell.vertexId());
		if (route.isEmpty()) {
			showError("No traversable route was found between the selected points.");
			return;
		}

		imagePanel.setRoutePoints(primaryGraph.toPointPath(route));
		reportArea.setText(buildRouteSummary(route));
	}

	private void compareImages() {
		if (primaryGraph == null || comparisonGraph == null) {
			showError("Load both the main image and the comparison image first.");
			return;
		}

		SimilarityResult result = similarityScorer.compare(primaryGraph, comparisonGraph);
		reportArea.setText("""
				Similarity detection complete.

				%s

				Main image graph:
				%s

				Comparison image graph:
				%s
				""".formatted(result.getSummary(), compactGraphFacts(primaryGraph),
				compactGraphFacts(comparisonGraph)));
	}

	private void resetSelections() {
		startCell = null;
		endCell = null;
		imagePanel.setRoutePoints(new ArrayListDS<>());
		imagePanel.setSelectedCells(null, null);
	}

	private String buildGraphSummary(ImageGraph graph, String intro) {
		SimpleList<ImageCell> potholes = damageDetector.detectPotholes(graph);
		double traversableCount = 0;

		for (ImageCell[] row : graph.getCells()) {
			for (ImageCell cell : row) {
				if (cell.isTraversable()) {
					traversableCount++;
				}
			}
		}

		double totalCells = graph.getCells().length * graph.getCells()[0].length;
		double traversableRatio = totalCells == 0 ? 0 : (traversableCount / totalCells) * 100.0;

		return """
				%s

				Graph facts:
				- Vertices: %d
				- Directed edges: %d
				- Grid cell size: %d pixels
				- Traversable ratio: %s%%
				- Pothole candidate cells: %d

				Interaction:
				- Click once to set a start point.
				- Click again to set an end point.
				- Use 'Run Dijkstra Route' to draw the shortest safe path.
				""".formatted(intro, graph.getGraph().vertexSet().size(), graph.getGraph().edgeCount(),
				graph.getCellSize(), DECIMAL_FORMAT.format(traversableRatio), potholes.size());
	}

	private String compactGraphFacts(ImageGraph graph) {
		int potholes = damageDetector.detectPotholes(graph).size();
		return "Vertices=" + graph.getGraph().vertexSet().size() + ", Edges=" + graph.getGraph().edgeCount()
				+ ", Potholes=" + potholes;
	}

	private String buildRouteSummary(SimpleList<String> route) {
		int totalCost = 0;
		for (int index = 0; index < route.size() - 1; index++) {
			String from = route.get(index);
			String to = route.get(index + 1);
			SimpleList<Node> neighbours = primaryGraph.getGraph().getNeighbours(from);
			for (int neighbourIndex = 0; neighbourIndex < neighbours.size(); neighbourIndex++) {
				Node edge = neighbours.get(neighbourIndex);
				if (edge.getName().equals(to)) {
					totalCost += edge.getWeight();
					break;
				}
			}
		}

		return """
				Path finding complete.

				- Route vertices: %d
				- Estimated path cost: %d
				- Start cell: %s
				- End cell: %s

				The yellow polyline is the Dijkstra shortest path through the image graph.
				Red squares show pothole-like cells that the route tries to avoid.
				""".formatted(route.size(), totalCost, startCell.vertexId(), endCell.vertexId());
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(frame, message, "Road Graph Explorer", JOptionPane.ERROR_MESSAGE);
	}

	private class SelectionListener extends MouseAdapter {
		@Override
		public void mouseClicked(MouseEvent event) {
			if (primaryGraph == null || primaryImage == null) {
				return;
			}

			Point imagePoint = imagePanel.toImagePoint(event.getPoint());
			if (imagePoint == null) {
				return;
			}

			ImageCell selected = primaryGraph.findNearestTraversable(imagePoint.x, imagePoint.y);
			if (selected == null) {
				showError("No traversable cell was found near that click.");
				return;
			}

			if (startCell == null || endCell != null) {
				startCell = selected;
				endCell = null;
				imagePanel.setRoutePoints(new ArrayListDS<>());
			} else {
				endCell = selected;
			}

			imagePanel.setSelectedCells(startCell, endCell);
			reportArea.setText("""
					Point selection updated.

					Start: %s
					End: %s

					Click again if you want to replace the current points.
					""".formatted(startCell == null ? "not set" : startCell.vertexId(),
					endCell == null ? "not set" : endCell.vertexId()));
		}
	}

	@SuppressWarnings("serial")
	private static class ImagePanel extends JPanel {
		private BufferedImage primaryImage;
		private SimpleList<ImageCell> potholes = new ArrayListDS<>();
		private SimpleList<Point> routePoints = new ArrayListDS<>();
		private ImageCell startCell;
		private ImageCell endCell;
		private double scale = 1.0;
		private int drawX;
		private int drawY;
		private int drawWidth;
		private int drawHeight;

		ImagePanel() {
			setPreferredSize(new Dimension(760, 700));
			setBackground(new Color(245, 247, 250));
			setBorder(BorderFactory.createLineBorder(new Color(210, 216, 224)));
		}

		void setPrimaryImage(BufferedImage primaryImage) {
			this.primaryImage = primaryImage;
			repaint();
		}

		void setPotholes(SimpleList<ImageCell> potholes) {
			this.potholes = potholes;
			repaint();
		}

		void setRoutePoints(SimpleList<Point> routePoints) {
			this.routePoints = routePoints;
			repaint();
		}

		void setSelectedCells(ImageCell startCell, ImageCell endCell) {
			this.startCell = startCell;
			this.endCell = endCell;
			repaint();
		}

		Point toImagePoint(Point panelPoint) {
			if (primaryImage == null) {
				return null;
			}
			if (panelPoint.x < drawX || panelPoint.x > drawX + drawWidth || panelPoint.y < drawY
					|| panelPoint.y > drawY + drawHeight) {
				return null;
			}

			int imageX = (int) ((panelPoint.x - drawX) / scale);
			int imageY = (int) ((panelPoint.y - drawY) / scale);
			imageX = Math.max(0, Math.min(imageX, primaryImage.getWidth() - 1));
			imageY = Math.max(0, Math.min(imageY, primaryImage.getHeight() - 1));
			return new Point(imageX, imageY);
		}

		@Override
		protected void paintComponent(Graphics graphics) {
			super.paintComponent(graphics);
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			if (primaryImage == null) {
				g2.setColor(new Color(120, 128, 138));
				g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
				g2.drawString("Load an aerial photo to begin graph analysis.", 24, 36);
				g2.dispose();
				return;
			}

			double widthScale = getWidth() / (double) primaryImage.getWidth();
			double heightScale = getHeight() / (double) primaryImage.getHeight();
			scale = Math.min(widthScale, heightScale);

			drawWidth = (int) Math.round(primaryImage.getWidth() * scale);
			drawHeight = (int) Math.round(primaryImage.getHeight() * scale);
			drawX = (getWidth() - drawWidth) / 2;
			drawY = (getHeight() - drawHeight) / 2;

			Image scaled = primaryImage.getScaledInstance(drawWidth, drawHeight, Image.SCALE_SMOOTH);
			g2.drawImage(scaled, drawX, drawY, null);

			g2.setColor(new Color(220, 54, 66, 160));
			for (int potholeIndex = 0; potholeIndex < potholes.size(); potholeIndex++) {
				ImageCell pothole = potholes.get(potholeIndex);
				int size = Math.max(4, (int) Math.round(8 * scale));
				int x = drawX + (int) Math.round(pothole.getCentreX() * scale) - (size / 2);
				int y = drawY + (int) Math.round(pothole.getCentreY() * scale) - (size / 2);
				g2.fillRect(x, y, size, size);
			}

			if (routePoints.size() > 1) {
				g2.setColor(new Color(255, 215, 0));
				g2.setStroke(new BasicStroke(Math.max(2f, (float) (3f * scale))));
				for (int index = 0; index < routePoints.size() - 1; index++) {
					Point from = routePoints.get(index);
					Point to = routePoints.get(index + 1);
					int x1 = drawX + (int) Math.round(from.x * scale);
					int y1 = drawY + (int) Math.round(from.y * scale);
					int x2 = drawX + (int) Math.round(to.x * scale);
					int y2 = drawY + (int) Math.round(to.y * scale);
					g2.drawLine(x1, y1, x2, y2);
				}
			}

			drawMarker(g2, startCell, new Color(34, 139, 34));
			drawMarker(g2, endCell, new Color(50, 90, 205));
			g2.dispose();
		}

		private void drawMarker(Graphics2D g2, ImageCell cell, Color color) {
			if (cell == null) {
				return;
			}
			int radius = Math.max(5, (int) Math.round(7 * scale));
			int x = drawX + (int) Math.round(cell.getCentreX() * scale) - radius;
			int y = drawY + (int) Math.round(cell.getCentreY() * scale) - radius;
			g2.setColor(color);
			g2.fillOval(x, y, radius * 2, radius * 2);
			g2.setColor(Color.WHITE);
			g2.drawOval(x, y, radius * 2, radius * 2);
		}
	}
}
